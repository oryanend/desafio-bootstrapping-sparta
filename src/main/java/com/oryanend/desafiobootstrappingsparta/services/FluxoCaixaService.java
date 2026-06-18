package com.oryanend.desafiobootstrappingsparta.services;

import com.oryanend.desafiobootstrappingsparta.entities.FluxoCaixa;
import com.oryanend.desafiobootstrappingsparta.entities.enums.BondType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FluxoCaixaService {
    private static final double valorFaceTituloTesouroNacional = 1_000.0;
    
    public List<FluxoCaixa> generateFluxoCaixas(BondType tipo, LocalDate dataVencimento, LocalDate dataBase) {
        return switch (tipo) {
            case LTN  -> fluxoCaixasLtn(dataVencimento);
            // case NTN_F -> fluxoCaixasNtnf(dataVencimento, dataBase);

            default -> throw new IllegalArgumentException("Tipo de título não suportado: '" + tipo + "'. Use 'LTN' ou 'NTN-F'.");
        };
    }

    private List<FluxoCaixa> fluxoCaixasLtn(LocalDate dataVencimento) {
        return List.of(new FluxoCaixa(dataVencimento, valorFaceTituloTesouroNacional));
    }
}
