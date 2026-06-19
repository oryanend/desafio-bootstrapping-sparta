package com.oryanend.desafiobootstrappingsparta.utils;

import com.oryanend.desafiobootstrappingsparta.services.utils.FeriadoLoaderUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URL;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@SpringBootTest
public class FeriadoLoaderDebugTest {
    @Test
    void debugLoadFeriados() throws Exception {
        Path feriadosPath = resourcePath("feriados_2026.xls");
        List<LocalDate> feriados = new FeriadoLoaderUtil().load(feriadosPath);

        System.out.println("\n=== FERIADOS CARREGADOS ===");
        System.out.println("Total: " + feriados.size());
        feriados.forEach(d -> System.out.println("- " + d));
    }

    private Path resourcePath(String filename) {
        URL url = Objects.requireNonNull(getClass().getClassLoader().getResource(filename));
        try {
            return Path.of(url.toURI());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

