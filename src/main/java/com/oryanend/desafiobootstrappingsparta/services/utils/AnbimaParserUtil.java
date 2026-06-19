package com.oryanend.desafiobootstrappingsparta.services.utils;

import com.oryanend.desafiobootstrappingsparta.entities.Bond;
import com.oryanend.desafiobootstrappingsparta.entities.ParseResult;
import com.oryanend.desafiobootstrappingsparta.entities.enums.BondType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.LTN;
import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.NTN_F;

@Component
public class AnbimaParserUtil {

    private static final Charset CHARSET_ANBIMA = StandardCharsets.ISO_8859_1;

    private static final int IDX_TIPO = 0;
    private static final int IDX_DATA_BASE = 1;
    private static final int IDX_DATA_VENCIMENTO = 4;
    private static final int IDX_TAXA_INDICATIVA = 7;
    private static final int IDX_PU = 8;

    public ParseResult parse(Path path) throws IOException {
        List<String> linhas = Files.readAllLines(path, CHARSET_ANBIMA);

        int indiceCabecalho = encontrarCabecalho(linhas);

        List<Bond> bonds = extrairBonds(linhas, indiceCabecalho);

        validarBondsEncontrados(bonds, path);

        return new ParseResult(bonds.get(0).getDataBase(), bonds);
    }

    private int encontrarCabecalho(List<String> linhas) {
        for (int i = 0; i < linhas.size(); i++) {
            if (linhas.get(i).strip().startsWith("Titulo@")) {
                return i;
            }
        }

        throw new IllegalArgumentException("Cabeçalho da ANBIMA não encontrado.");
    }

    private List<Bond> extrairBonds(List<String> linhas, int indiceCabecalho) {
        List<Bond> bonds = new ArrayList<>();

        for (int i = indiceCabecalho + 1; i < linhas.size(); i++) {
            Bond bond = converterLinhaParaBond(linhas.get(i));

            if (bond != null) {
                bonds.add(bond);
            }
        }

        return bonds;
    }

    private Bond converterLinhaParaBond(String linha) {
        linha = linha.strip();

        if (linha.isEmpty()) {
            return null;
        }

        String[] campos = linha.split("@");

        if (campos.length <= IDX_PU) {
            return null;
        }

        String tipoStr = campos[IDX_TIPO].strip();

        if (!isTituloPrefixado(tipoStr)) {
            return null;
        }

        BondType tipo = BondType.valueOf(tipoStr.replace("-", "_"));

        if (!isTituloPrefixado(String.valueOf(tipo))) {
            return null;
        }

        try {
            return new Bond(
                    tipo,
                    converterParaData(campos[IDX_DATA_BASE]),
                    converterParaData(campos[IDX_DATA_VENCIMENTO]),
                    converterParaDoubleBrasileiro(campos[IDX_TAXA_INDICATIVA]) / 100.0,
                    converterParaDoubleBrasileiro(campos[IDX_PU])
            );
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isTituloPrefixado(String tipo) {
        return "LTN".equals(tipo) || "NTN-F".equals(tipo) || "NTN_F".equals(tipo);
    }

    private LocalDate converterParaData(String valor) {
        valor = valor.strip();

        return LocalDate.of(
                Integer.parseInt(valor.substring(0, 4)),
                Integer.parseInt(valor.substring(4, 6)),
                Integer.parseInt(valor.substring(6, 8))
        );
    }

    private double converterParaDoubleBrasileiro(String valor) {
        return Double.parseDouble(valor.strip().replace(",", "."));
    }

    private void validarBondsEncontrados(List<Bond> bonds, Path path) {
        if (bonds.isEmpty()) {
            throw new IllegalArgumentException("Nenhum título LTN ou NTN-F encontrado no arquivo: " + path);
        }
    }
}