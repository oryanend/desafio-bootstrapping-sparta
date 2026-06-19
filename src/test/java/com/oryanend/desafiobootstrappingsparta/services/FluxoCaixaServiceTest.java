package com.oryanend.desafiobootstrappingsparta.services;

import com.oryanend.desafiobootstrappingsparta.entities.FluxoCaixa;
import com.oryanend.desafiobootstrappingsparta.entities.enums.BondType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.LTN;
import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.NTN_F;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class FluxoCaixaServiceTest {
    @Autowired private FluxoCaixaService service;

    private LocalDate dataBase, dataMaturidade, dataFluxoCaixaProximoAno;

    private double valorFaceTituloTesouroNacional;
    private double taxaAnualCupomNTNF;
    private double cupomNTNF;

    @BeforeEach
    void setUp() {
        dataBase = LocalDate.of(2024, 6, 1);
        dataFluxoCaixaProximoAno = LocalDate.of(2027, 1, 1);
        dataMaturidade = LocalDate.of(2026, 7, 1);

        valorFaceTituloTesouroNacional = 1_000.0;
        taxaAnualCupomNTNF = 0.10;
        cupomNTNF = valorFaceTituloTesouroNacional * (Math.pow(1 + taxaAnualCupomNTNF, 0.5) - 1);
    }

    @Test
    void ltnShouldHaveExactlyOneFluxoCaixa() {
        List<FluxoCaixa> cfs = service.generateFluxoCaixas(LTN, dataMaturidade, dataBase);

        assertEquals(1, cfs.size());
    }

    @Test
    void ltnShouldPayFaceValueAtMaturity() {
        List<FluxoCaixa> cfs = service.generateFluxoCaixas(LTN, dataMaturidade, dataBase);

        assertEquals(dataMaturidade, cfs.get(0).getDataPagamento());
        assertEquals(valorFaceTituloTesouroNacional, cfs.get(0).getValorPago(), 1e-6);
    }

    // Testes para `generateFluxoCaixas()`
    @Test
    void generateFluxoCaixasShouldReturnOneCashFlowForLtn() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(LTN, dataMaturidade, dataBase);

        assertEquals(1, fluxosCaixa.size());
    }

    @Test
    void generateFluxoCaixasShouldPayFaceValueAtLtnMaturity() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(LTN, dataMaturidade, dataBase);

        assertEquals(dataMaturidade, fluxosCaixa.get(0).getDataPagamento());
        assertEquals(valorFaceTituloTesouroNacional, fluxosCaixa.get(0).getValorPago(), 1e-6);
    }

    @Test
    void generateFluxoCaixasShouldCreateTwoCashFlowsForNtnfJan2027() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(NTN_F, dataFluxoCaixaProximoAno, dataBase);

        assertEquals(6, fluxosCaixa.size());
    }

    @Test
    void generateFluxoCaixasShouldCreateFirstCouponOnJul2024() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(NTN_F, dataFluxoCaixaProximoAno, dataBase);

        assertEquals(LocalDate.of(2024, 7, 1), fluxosCaixa.get(0).getDataPagamento());
    }

    @Test
    void generateFluxoCaixasShouldCreateSecondCouponOnJan2027() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(NTN_F, dataFluxoCaixaProximoAno, dataBase);

        assertEquals(dataFluxoCaixaProximoAno, fluxosCaixa.get(fluxosCaixa.size() - 1).getDataPagamento());
    }

    @Test
    void generateFluxoCaixasShouldCalculateIntermediateCouponCorrectly() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(NTN_F, dataFluxoCaixaProximoAno, dataBase);

        assertEquals(cupomNTNF, fluxosCaixa.get(0).getValorPago(), 1e-4);
    }

    @Test
    void generateFluxoCaixasShouldPayCouponPlusPrincipalAtMaturity() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(NTN_F, dataFluxoCaixaProximoAno, dataBase);

        double valorEsperado = cupomNTNF + valorFaceTituloTesouroNacional;
        FluxoCaixa fluxoVencimento = fluxosCaixa.get(fluxosCaixa.size() - 1);

        assertEquals(valorEsperado, fluxoVencimento.getValorPago(), 1e-4);
    }

    @Test
    void generateFluxoCaixasShouldThrowExceptionForUnsupportedBondType() {
        assertThrows(IllegalArgumentException.class, () -> service.generateFluxoCaixas(BondType.valueOf("NTN-B"), dataFluxoCaixaProximoAno, dataBase));
    }

    @Test
    void generateFluxoCaixasShouldReturnChronologicallyOrderedCashFlows() {
        List<FluxoCaixa> fluxosCaixa = service.generateFluxoCaixas(NTN_F, LocalDate.of(2028, 7, 1), dataBase);

        for (int i = 0; i < fluxosCaixa.size() - 1; i++) {
            assertTrue(fluxosCaixa.get(i).getDataPagamento().isBefore(fluxosCaixa.get(i + 1).getDataPagamento()));
        }
    }
}
