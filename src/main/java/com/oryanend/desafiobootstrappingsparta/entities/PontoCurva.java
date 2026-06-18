package com.oryanend.desafiobootstrappingsparta.entities;

import java.time.LocalDate;

public class PontoCurva {
    private LocalDate dataVertice;
    private Integer diasUteis;
    private Double prazoAnos;
    private Double fatorDesconto;
    private Double taxaSpot;

    public PontoCurva() {
    }

    public PontoCurva(LocalDate dataVertice, Integer diasUteis, Double prazoAnos, Double fatorDesconto, Double taxaSpot) {
        this.dataVertice = dataVertice;
        this.diasUteis = diasUteis;
        this.prazoAnos = prazoAnos;
        this.fatorDesconto = fatorDesconto;
        this.taxaSpot = taxaSpot;
    }

    public LocalDate getDataVertice() {
        return dataVertice;
    }

    public void setDataVertice(LocalDate dataVertice) {
        this.dataVertice = dataVertice;
    }

    public Integer getDiasUteis() {
        return diasUteis;
    }

    public void setDiasUteis(Integer diasUteis) {
        this.diasUteis = diasUteis;
    }

    public Double getPrazoAnos() {
        return prazoAnos;
    }

    public void setPrazoAnos(Double prazoAnos) {
        this.prazoAnos = prazoAnos;
    }

    public Double getFatorDesconto() {
        return fatorDesconto;
    }

    public void setFatorDesconto(Double fatorDesconto) {
        this.fatorDesconto = fatorDesconto;
    }

    public Double getTaxaSpot() {
        return taxaSpot;
    }

    public void setTaxaSpot(Double taxaSpot) {
        this.taxaSpot = taxaSpot;
    }
}
