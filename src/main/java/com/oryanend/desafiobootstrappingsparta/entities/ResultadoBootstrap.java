package com.oryanend.desafiobootstrappingsparta.entities;

import java.time.LocalDate;
import java.util.List;

public class ResultadoBootstrap {
    private LocalDate dataBase;
    private Double erroReprecificacao;

    private List<PontoCurva> pontosDeCurva;

    public ResultadoBootstrap() {
    }

    public ResultadoBootstrap(LocalDate dataBase, Double erroReprecificacao, List<PontoCurva> pontosDeCurva) {
        this.dataBase = dataBase;
        this.erroReprecificacao = erroReprecificacao;
        this.pontosDeCurva = pontosDeCurva;
    }

    public LocalDate getDataBase() {
        return dataBase;
    }

    public void setDataBase(LocalDate dataBase) {
        this.dataBase = dataBase;
    }

    public Double getErroReprecificacao() {
        return erroReprecificacao;
    }

    public void setErroReprecificacao(Double erroReprecificacao) {
        this.erroReprecificacao = erroReprecificacao;
    }

    public List<PontoCurva> getPontosDeCurva() {
        return pontosDeCurva;
    }

    public void setPontosDeCurva(List<PontoCurva> pontosDeCurva) {
        this.pontosDeCurva = pontosDeCurva;
    }

    public void addPontosDeCurva(PontoCurva ponto){
        pontosDeCurva.add(ponto);
    }
}
