package com.oryanend.desafiobootstrappingsparta.entities;

import java.time.LocalDate;
import java.util.List;

public class ParseResult {
    private LocalDate dataBase;
    private List<Bond> bonds;

    public ParseResult() {
    }

    public ParseResult(LocalDate dataBase, List<Bond> bonds) {
        this.dataBase = dataBase;
        this.bonds = bonds;
    }

    public LocalDate getDataBase() {
        return dataBase;
    }

    public List<Bond> getBonds() {
        return bonds;
    }

    public void setDataBase(LocalDate dataBase) {
        this.dataBase = dataBase;
    }

    public void setBonds(List<Bond> bonds) {
        this.bonds = bonds;
    }
}
