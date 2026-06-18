package com.oryanend.desafiobootstrappingsparta.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
public class AlgebraLinearUtilTest {
    private static final double EPSILON = 1e-10;

    private Double cupom;

    @BeforeEach
    void setUp() {
        cupom = 1_000.0 * (Math.pow(1.10, 0.5) - 1.0);
    }

    @Test
    void substituicaoParaFrenteShouldReturnCorrectSolution() {
        double[][] matrizFluxosCaixa = {
                {1.0, 0.0, 0.0},
                {0.0, 1.0, 0.0},
                {0.0, 0.0, 1.0}
        };

        double[] vetorPrecosMercado = {3.0, 7.0, 11.0};
        double[] fatoresDescontoCalculados = AlgebraLinearUtil.substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertArrayEquals(vetorPrecosMercado, fatoresDescontoCalculados, EPSILON);
    }

    @Test
    void substituicaoParaFrenteShouldSolve2x2SystemSuccessfully() {
        double[][] matrizFluxosCaixa = {{2.0, 0.0}, {3.0, 4.0}};
        double[] vetorPrecosMercado = {4.0, 11.0};

        double[] fatoresDescontoCalculados = AlgebraLinearUtil.substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertEquals(2.0,  fatoresDescontoCalculados[0], EPSILON);
        assertEquals(1.25, fatoresDescontoCalculados[1], EPSILON);
    }

    @Test
    void substituicaoParaFrenteShouldPassChallengeFromPDF() {
        double[][] C = {
                {1000.0, 0.0, 0.0},
                {0.0, 1000.0, 0.0},
                {cupom, 0.0, 1000.0 + cupom}
        };
        double[] P = {988.866252, 956.259296, 1019.143414};

        double[] d = AlgebraLinearUtil.substituicaoParaFrente(C, P);

        assertEquals(0.988866, d[0], 1e-4);
        assertEquals(0.956259, d[1], 1e-4);
        assertEquals(0.925696, d[2], 1e-4);
    }
}
