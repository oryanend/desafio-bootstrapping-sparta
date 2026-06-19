package com.oryanend.desafiobootstrappingsparta.services;

import com.oryanend.desafiobootstrappingsparta.entities.Bond;
import com.oryanend.desafiobootstrappingsparta.entities.ResultadoBootstrap;
import com.oryanend.desafiobootstrappingsparta.entities.PontoCurva;
import com.oryanend.desafiobootstrappingsparta.entities.FluxoCaixa;
import com.oryanend.desafiobootstrappingsparta.entities.enums.BondType;
import com.oryanend.desafiobootstrappingsparta.services.utils.AlgebraLinearUtil;
import com.oryanend.desafiobootstrappingsparta.services.utils.DiasUteisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.LTN;

@Service
public class BootstrapService {
    @Autowired private FluxoCaixaService fluxoCaixaService;

    private static final int baseDiasUteis = 252;
    private static final double toleranciaRepreco = 1e-4;

    public ResultadoBootstrap bootstrap(List<Bond> bonds, LocalDate dataBase, List<LocalDate> feriados) {
        List<Bond> bondsSelecionados = selecionarUmTituloPorVencimento(bonds, dataBase);
        Map<Bond, List<FluxoCaixa>> fluxosCaixaPorTitulo = gerarFluxosCaixa(bondsSelecionados, dataBase);
        List<LocalDate> datasPagamento = obterDatasPagamentoUnicas(fluxosCaixaPorTitulo);

        validarSistemaQuadrado(bondsSelecionados, datasPagamento);

        Map<LocalDate, Integer> dataParaColuna = gerarMapeamentoDataParaColuna(datasPagamento);
        double[][] matrizFluxosCaixa = montarMatrizFluxosCaixa(fluxosCaixaPorTitulo, dataParaColuna, datasPagamento.size());
        double[] vetorPrecosMercado = montarVetorPrecosMercado(bondsSelecionados);

        AlgebraLinearUtil.isMatrizTriangular(matrizFluxosCaixa, 1e-8);

        double[] fatoresDescontoCalculados = AlgebraLinearUtil.substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);
        List<PontoCurva> curva = gerarCurva(datasPagamento, fatoresDescontoCalculados, dataBase, feriados);
        double erroRepreco = AlgebraLinearUtil.maxReprecoError(matrizFluxosCaixa, vetorPrecosMercado, fatoresDescontoCalculados);

        validarErroRepreco(erroRepreco);

        return new ResultadoBootstrap(dataBase, erroRepreco, curva);
    }

    private List<Bond> selecionarUmTituloPorVencimento(List<Bond> bonds, LocalDate dataBase) {
        Map<LocalDate, List<Bond>> bondsPorVencimento = new TreeMap<>(
                bonds.stream().collect(Collectors.groupingBy(Bond::getDataVencimento))
        );

        List<Bond> selecionados = new ArrayList<>();
        Set<LocalDate> verticesConhecidos = new HashSet<>();

        for (Map.Entry<LocalDate, List<Bond>> grupo : bondsPorVencimento.entrySet()) {
            LocalDate vencimento = grupo.getKey();

            List<Bond> candidatos = grupo.getValue().stream()
                    .sorted(Comparator.comparing(b -> b.getTipo() == LTN ? 0 : 1))
                    .toList();

            Bond escolhido = escolherCandidatoCompativel(candidatos, dataBase, verticesConhecidos);

            if (escolhido != null) {
                selecionados.add(escolhido);
                verticesConhecidos.add(vencimento);
            }
        }

        return selecionados;
    }

    private Bond escolherCandidatoCompativel(
            List<Bond> candidatos, LocalDate dataBase, Set<LocalDate> verticesConhecidos) {

        for (Bond candidato : candidatos) {
            List<FluxoCaixa> fluxos = fluxoCaixaService.generateFluxoCaixas(
                    candidato.getTipo(), candidato.getDataVencimento(), dataBase);

            boolean compativel = fluxos.stream()
                    .filter(fc -> !fc.getDataPagamento().equals(candidato.getDataVencimento()))
                    .allMatch(fc -> verticesConhecidos.contains(fc.getDataPagamento()));

            if (compativel) {
                return candidato;
            }
        }

        return null;
    }

    private Map<Bond, List<FluxoCaixa>> gerarFluxosCaixa(List<Bond> bonds, LocalDate dataBase) {
        Map<Bond, List<FluxoCaixa>> fluxosCaixaPorTitulo = new LinkedHashMap<>();

        for (Bond bond : bonds) {
            fluxosCaixaPorTitulo.put(bond, fluxoCaixaService.generateFluxoCaixas(bond.getTipo(), bond.getDataVencimento(), dataBase));
        }

        return fluxosCaixaPorTitulo;
    }

    private List<LocalDate> obterDatasPagamentoUnicas(Map<Bond, List<FluxoCaixa>> fluxosCaixaPorTitulo) {
        Set<LocalDate> datasPagamento = new TreeSet<>();

        for (List<FluxoCaixa> fluxosCaixa : fluxosCaixaPorTitulo.values()) {
            for (FluxoCaixa fluxoCaixa : fluxosCaixa) {
                datasPagamento.add(fluxoCaixa.getDataPagamento());
            }
        }

        return new ArrayList<>(datasPagamento);
    }

    private void validarSistemaQuadrado(List<Bond> bondsSelecionados, List<LocalDate> datasPagamento) {

        if (bondsSelecionados.size() != datasPagamento.size()) {
            throw new IllegalStateException(
                    String.format("Sistema não quadrado: %d títulos e %d datas de pagamento.", bondsSelecionados.size(), datasPagamento.size())
            );

        }

    }

    private Map<LocalDate, Integer> gerarMapeamentoDataParaColuna(List<LocalDate> datasPagamento) {
        Map<LocalDate, Integer> dataParaColuna = new HashMap<>();

        for (int i = 0; i < datasPagamento.size(); i++) {
            dataParaColuna.put(datasPagamento.get(i), i);
        }

        return dataParaColuna;
    }

    private double[][] montarMatrizFluxosCaixa(Map<Bond, List<FluxoCaixa>> fluxosCaixaPorTitulo, Map<LocalDate, Integer> dataParaColuna, int quantidadeColunas) {
        double[][] matrizFluxosCaixa = new double[fluxosCaixaPorTitulo.size()][quantidadeColunas];

        int linha = 0;

        for (Map.Entry<Bond, List<FluxoCaixa>> entry : fluxosCaixaPorTitulo.entrySet()) {
            for (FluxoCaixa fluxoCaixa : entry.getValue()) {
                int coluna = dataParaColuna.get(fluxoCaixa.getDataPagamento());
                matrizFluxosCaixa[linha][coluna] = fluxoCaixa.getValorPago();
            }
            linha++;
        }

        return matrizFluxosCaixa;
    }

    private double[] montarVetorPrecosMercado(List<Bond> bondsSelecionados) {
        double[] vetorPrecosMercado = new double[bondsSelecionados.size()];

        for (int i = 0; i < bondsSelecionados.size(); i++) {
            vetorPrecosMercado[i] = bondsSelecionados.get(i).getPrecoUnitario();
        }

        return vetorPrecosMercado;
    }

    private List<PontoCurva> gerarCurva(List<LocalDate> datasPagamento, double[] fatoresDescontoCalculados, LocalDate dataBase, List<LocalDate> feriados) {

        DiasUteisUtil diasUteisUtil = new DiasUteisUtil(feriados);

        List<PontoCurva> curva = new ArrayList<>();

        for (int i = 0; i < datasPagamento.size(); i++) {
            LocalDate dataPagamento = datasPagamento.get(i);

            int diasUteis = diasUteisUtil.count(dataBase, dataPagamento);

            double prazoAnos = diasUteis / (double) baseDiasUteis;
            double fatorDesconto = fatoresDescontoCalculados[i];
            double taxaSpot = Math.pow(fatorDesconto, -1.0 / prazoAnos) - 1.0;

            curva.add(new PontoCurva(
                            dataPagamento,
                            diasUteis,
                            round4(prazoAnos),
                            round6(fatorDesconto),
                            round6(taxaSpot)
                    )
            );
        }

        return curva;
    }

    private void validarErroRepreco(double erroRepreco) {
        if (erroRepreco > toleranciaRepreco) {
            throw new IllegalStateException(
                    String.format("Erro de re-precificação %.10f excede a tolerância %.10f.", erroRepreco, toleranciaRepreco)
            );
        }
    }

    private double round4(double valor) {
        return Math.round(valor * 10_000.0) / 10_000.0;
    }

    private double round6(double valor) {
        return Math.round(valor * 1_000_000.0) / 1_000_000.0;
    }
}