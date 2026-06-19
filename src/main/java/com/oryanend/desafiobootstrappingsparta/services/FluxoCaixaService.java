package com.oryanend.desafiobootstrappingsparta.services;

import com.oryanend.desafiobootstrappingsparta.entities.FluxoCaixa;
import com.oryanend.desafiobootstrappingsparta.entities.enums.BondType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class FluxoCaixaService {
    private static final double valorFaceTituloTesouroNacional = 1_000.0;
    private static final double taxaAnualCupomNTNF = 0.10;
    private static final double cupomNTNF = valorFaceTituloTesouroNacional * (Math.pow(1 + taxaAnualCupomNTNF, 0.5) - 1);
    
    public List<FluxoCaixa> generateFluxoCaixas(BondType tipo, LocalDate dataVencimento, LocalDate dataBase) {
        return switch (tipo) {
            case LTN  -> fluxoCaixasLtn(dataVencimento);
            case NTN_F -> fluxoCaixasNtnf(dataVencimento, dataBase);

            default -> throw new IllegalArgumentException("Tipo de título não suportado: '" + tipo + "'. Use 'LTN' ou 'NTN-F'.");
        };
    }

    private List<FluxoCaixa> fluxoCaixasLtn(LocalDate dataVencimento) {
        return List.of(new FluxoCaixa(dataVencimento, valorFaceTituloTesouroNacional));
    }

    private List<FluxoCaixa> fluxoCaixasNtnf(LocalDate dataVencimento, LocalDate dataBase) {
        List<FluxoCaixa> FluxoCaixas = new ArrayList<>();

        for (int ano = dataBase.getYear(); ano <= dataVencimento.getYear(); ano++) {
            for (Month cupomMes : new Month[]{Month.JANUARY, Month.JULY}) {
                LocalDate dataPagamento = LocalDate.of(ano, cupomMes, 1);

                if (!dataPagamento.isAfter(dataBase) || dataPagamento.isAfter(dataVencimento)) {
                    continue;
                }

                double valorPago = dataPagamento.equals(dataVencimento) ? cupomNTNF + valorFaceTituloTesouroNacional : cupomNTNF;

                FluxoCaixas.add(new FluxoCaixa(dataPagamento, valorPago));
            }
        }

        FluxoCaixas.sort(Comparator.comparing(FluxoCaixa::getDataPagamento));
        return FluxoCaixas;
    }
}
