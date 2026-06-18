package com.oryanend.desafiobootstrappingsparta.services.utils;

public class AlgebraLinearUtil {

    public static double[] substituicaoParaFrente(double[][] matrizFluxosCaixa, double[] vetorPrecosMercado) {
        int tamanhoVetorPrecosMercado = vetorPrecosMercado.length;
        double[] x = new double[tamanhoVetorPrecosMercado];

        for (int i = 0; i < tamanhoVetorPrecosMercado; i++) {
            if (Math.abs(matrizFluxosCaixa[i][i]) < 1e-12) {
                throw new ArithmeticException("Matriz singular: L[" + i + "][" + i + "] ≈ 0. " + "Verifique se há dois títulos com o mesmo vencimento.");
            }

            double knownSum = 0.0;

            for (int j = 0; j < i; j++) {
                knownSum += matrizFluxosCaixa[i][j] * x[j];
            }

            x[i] = (vetorPrecosMercado[i] - knownSum) / matrizFluxosCaixa[i][i];
        }

        return x;
    }

    public static double maxReprecoError(double[][] matrizFluxosCaixa, double[] vetorPrecosMercado, double[] fatoresDescontoCalculados) {
        int m = matrizFluxosCaixa.length;
        int n = fatoresDescontoCalculados.length;
        double maxError = 0.0;

        for (int row = 0; row < m; row++) {
            double pHat = 0.0;

            for (int col = 0; col < n; col++) {
                pHat += matrizFluxosCaixa[row][col] * fatoresDescontoCalculados[col];
            }

            maxError = Math.max(maxError, Math.abs(pHat - vetorPrecosMercado[row]));
        }

        return maxError;
    }

    public static void isMatrizTriangular(double[][] matrizFluxosCaixa, double tol) {
        for (int row = 0; row < matrizFluxosCaixa.length; row++) {
            for (int col = row + 1; col < matrizFluxosCaixa[row].length; col++) {
                if (Math.abs(matrizFluxosCaixa[row][col]) > tol) {
                    throw new IllegalStateException(String.format("Matriz não é triangular inferior: C[%d][%d] = %.4e " + "(acima da diagonal). Verifique a seleção dos títulos.", row, col, matrizFluxosCaixa[row][col]));
                }
            }
        }
    }

}
