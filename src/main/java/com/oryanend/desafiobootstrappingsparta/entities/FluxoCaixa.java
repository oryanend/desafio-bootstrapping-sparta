package com.oryanend.desafiobootstrappingsparta.entities;

import java.time.LocalDate;

public class FluxoCaixa {
    private LocalDate dataPagamento;
    private Double valorPago;

    public FluxoCaixa() {
    }

    public FluxoCaixa(LocalDate dataPagamento, Double valorPago) {
        this.dataPagamento = dataPagamento;
        this.valorPago = valorPago;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public Double getValorPago() {
        return valorPago;
    }

    public void setValorPago(Double valorPago) {
        this.valorPago = valorPago;
    }
}
