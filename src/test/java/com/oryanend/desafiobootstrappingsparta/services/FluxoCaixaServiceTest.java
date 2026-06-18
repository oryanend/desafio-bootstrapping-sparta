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
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
public class FluxoCaixaServiceTest {
    @Autowired private FluxoCaixaService service;

    private LocalDate dataBase, dataMaturidade;

    private double valorFaceTituloTesouroNacional;

    @BeforeEach
    void setUp() {
        dataBase = LocalDate.of(2024, 6, 1);
        dataMaturidade = LocalDate.of(2026, 7, 1);

        valorFaceTituloTesouroNacional = 1_000.0;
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

}
