package com.oryanend.desafiobootstrappingsparta.entities;

import com.oryanend.desafiobootstrappingsparta.entities.enums.BondType;

import java.time.LocalDate;

public class Bond {
    private BondType tipo;
    private LocalDate dataBase;
    private LocalDate dataVencimento;
    private Double taxaIndicativa;
    private Double precoUnitario;

    public Bond() {
    }

    public Bond(BondType tipo, LocalDate dataBase, LocalDate dataVencimento, Double taxaIndicativa, Double precoUnitario) {
        this.tipo = tipo;
        this.dataBase = dataBase;
        this.dataVencimento = dataVencimento;
        this.taxaIndicativa = taxaIndicativa;
        this.precoUnitario = precoUnitario;
    }

    public BondType getTipo() {
        return tipo;
    }

    public void setTipo(BondType tipo) {
        this.tipo = tipo;
    }

    public LocalDate getDataBase() {
        return dataBase;
    }

    public void setDataBase(LocalDate dataBase) {
        this.dataBase = dataBase;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public Double getTaxaIndicativa() {
        return taxaIndicativa;
    }

    public void setTaxaIndicativa(Double taxaIndicativa) {
        this.taxaIndicativa = taxaIndicativa;
    }

    public Double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(Double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }
}
