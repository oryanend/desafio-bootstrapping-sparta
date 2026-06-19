package com.oryanend.desafiobootstrappingsparta.services.utils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

public class DiasUteisUtil {
    private static final Integer baseDiasUteis = 252;
    private Set<LocalDate> feriados;

    public DiasUteisUtil() {
    }

    public DiasUteisUtil(Collection<LocalDate> feriados) {
        this.feriados = Set.copyOf(feriados);
    }

    public Integer count(LocalDate dataBase, LocalDate dataPagamento){
        int count = 0;
        LocalDate current = dataBase.plusDays(1);

        while (!current.isAfter(dataPagamento)) {
            if (isFeriado(current)) {
                System.out.println("Feriado encontrado: " + current);
            }

            if (isDiaUtil(current)) {
                count++;
            }

            current = current.plusDays(1);
        }

        return count;
    }

    public Double prazoAnos (LocalDate dataBase, LocalDate dataPagamento){
        return count(dataBase, dataPagamento) / (double) baseDiasUteis;
    }

    private boolean isDiaUtil(LocalDate date) {
        return !isFimSemana(date) && !isFeriado(date);
    }

    private boolean isFimSemana(LocalDate date) {
        return date.getDayOfWeek().getValue() >= 6; // Sábado (6) e Domingo (7)
    }

    private boolean isFeriado(LocalDate date) {
        return feriados != null && feriados.contains(date);
    }
}
