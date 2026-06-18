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

    // Variáveis da fórmula do sistema linear
    private double[][] matrizFluxosCaixa;
    private double[] vetorPrecosMercado;
    private double[] fatoresDescontoCalculados;

    @BeforeEach
    void setUp() {
        cupom = 1_000.0 * (Math.pow(1.10, 0.5) - 1.0);
    }

    @Test
    void substituicaoParaFrenteShouldReturnCorrectSolution() {
        matrizFluxosCaixa = new double[][]{
                {1.0, 0.0, 0.0},
                {0.0, 1.0, 0.0},
                {0.0, 0.0, 1.0}
        };

        vetorPrecosMercado = new double[]{3.0, 7.0, 11.0};
        fatoresDescontoCalculados = AlgebraLinearUtil.substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertArrayEquals(vetorPrecosMercado, fatoresDescontoCalculados, EPSILON);
    }

    @Test
    void substituicaoParaFrenteShouldSolve2x2SystemSuccessfully() {
        matrizFluxosCaixa = new double[][]{{2.0, 0.0}, {3.0, 4.0}};
        vetorPrecosMercado = new double[]{4.0, 11.0};

        fatoresDescontoCalculados = AlgebraLinearUtil.substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertEquals(2.0,  fatoresDescontoCalculados[0], EPSILON);
        assertEquals(1.25, fatoresDescontoCalculados[1], EPSILON);
    }

    @Test
    void substituicaoParaFrenteShouldPassChallengeFromPDF() {
        matrizFluxosCaixa = new double[][]{
                {1000.0, 0.0, 0.0},
                {0.0, 1000.0, 0.0},
                {cupom, 0.0, 1000.0 + cupom}
        };
        vetorPrecosMercado = new double[]{988.866252, 956.259296, 1019.143414};

        fatoresDescontoCalculados = AlgebraLinearUtil.substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertEquals(0.988866, fatoresDescontoCalculados[0], 1e-4);
        assertEquals(0.956259, fatoresDescontoCalculados[1], 1e-4);
        assertEquals(0.925696, fatoresDescontoCalculados[2], 1e-4);
    }
}
