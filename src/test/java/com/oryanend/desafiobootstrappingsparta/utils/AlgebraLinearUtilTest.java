package com.oryanend.desafiobootstrappingsparta.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static com.oryanend.desafiobootstrappingsparta.services.utils.AlgebraLinearUtil.*;
import static org.junit.jupiter.api.Assertions.*;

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

        matrizFluxosCaixa = new double[][]{
                {1000.0, 0.0, 0.0},
                {0.0, 1000.0, 0.0},
                {cupom, 0.0, 1000.0 + cupom}
        };

        vetorPrecosMercado = new double[]{988.866252, 956.259296, 1019.143414};
        fatoresDescontoCalculados = substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);
    }

    // Testes para `substituicaoParaFrente()`
    @Test
    void substituicaoParaFrenteShouldReturnCorrectSolution() {
        matrizFluxosCaixa = new double[][]{
                {1.0, 0.0, 0.0},
                {0.0, 1.0, 0.0},
                {0.0, 0.0, 1.0}
        };

        vetorPrecosMercado = new double[]{3.0, 7.0, 11.0};
        fatoresDescontoCalculados = substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertArrayEquals(vetorPrecosMercado, fatoresDescontoCalculados, EPSILON);
    }

    @Test
    void substituicaoParaFrenteShouldSolve2x2SystemSuccessfully() {
        matrizFluxosCaixa = new double[][]{{2.0, 0.0}, {3.0, 4.0}};
        vetorPrecosMercado = new double[]{4.0, 11.0};

        fatoresDescontoCalculados = substituicaoParaFrente(matrizFluxosCaixa, vetorPrecosMercado);

        assertEquals(2.0,  fatoresDescontoCalculados[0], EPSILON);
        assertEquals(1.25, fatoresDescontoCalculados[1], EPSILON);
    }

    @Test
    void substituicaoParaFrenteShouldPassChallengeFromPDF() {
        assertEquals(0.988866, fatoresDescontoCalculados[0], 1e-4);
        assertEquals(0.956259, fatoresDescontoCalculados[1], 1e-4);
        assertEquals(0.925696, fatoresDescontoCalculados[2], 1e-4);
    }

    // Testes para `.maxReprecoError()`
    @Test
    void maxReprecoErrorShouldBeNearZero() {
        double error = maxReprecoError(matrizFluxosCaixa, vetorPrecosMercado, fatoresDescontoCalculados);

        assertEquals(0.0, error, EPSILON);
        assertTrue(error < 1e-4, "Erro de re-precificação deve ser < 1e-4, obtido: " + error);
    }

    // Testes para `.isMatrizTriangular()`
    @Test
    void isMatrizTriangularShouldNotThrowForLowerTriangularMatrix() {
        isMatrizTriangular(matrizFluxosCaixa, EPSILON);
    }

    @Test
    void isMatrizTriangularShouldThrowArithmeticExceptionWhenSingularMatrix() {
        double[][] matrizSingular = {{0.0, 0.0}, {1.0, 2.0}};

        assertThrows(ArithmeticException.class, () -> substituicaoParaFrente(matrizSingular, vetorPrecosMercado));
    }
}
