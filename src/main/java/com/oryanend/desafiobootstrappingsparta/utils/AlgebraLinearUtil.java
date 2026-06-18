package com.oryanend.desafiobootstrappingsparta.utils;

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
}
