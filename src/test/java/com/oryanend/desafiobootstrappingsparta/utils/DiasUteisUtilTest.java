package com.oryanend.desafiobootstrappingsparta.utils;

import com.oryanend.desafiobootstrappingsparta.services.utils.DiasUteisUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest
@Transactional
public class DiasUteisUtilTest {
    private LocalDate dataBaseInicio;
    private LocalDate dataBaseFinal;

    private List<LocalDate> feriados;

    private DiasUteisUtil diasUteisUtil;

    @BeforeEach
    void setUp() {
        dataBaseInicio = LocalDate.of(2026, 6, 1);
        dataBaseFinal = LocalDate.of(2026, 7, 1);
        
        // Lista de Feriados relevantes para o período jun/2026 - jan/2027
        feriados = List.of(
                LocalDate.of(2026,  6,  4),   // Corpus Christi
                LocalDate.of(2026,  9,  7),   // Independência
                LocalDate.of(2026, 10, 12),   // N.S. Aparecida
                LocalDate.of(2026, 11,  2),   // Finados
                LocalDate.of(2026, 11, 15),   // Proclamação da República (domingo)
                LocalDate.of(2026, 12, 25),   // Natal
                LocalDate.of(2027,  1,  1)    // Ano Novo
        );

        feriados = new ArrayList<>(feriados);
        diasUteisUtil = new DiasUteisUtil(feriados);
    }

    // Testes `.count()`
    @Test
    void diasUteisToJulhoShouldBe21() {
        int diasUteis = diasUteisUtil.count(dataBaseInicio, dataBaseFinal);
        assertEquals(21, diasUteis);
    }

    @Test
    void finalDeSemanaShouldNotBeCountedWhenDataStillSameWeek() {
        dataBaseInicio = LocalDate.of(2026, 6, 20); // Sabado
        dataBaseFinal = LocalDate.of(2026, 6, 21); // Domingo

        int diasUteis = diasUteisUtil.count(dataBaseInicio, dataBaseFinal);

        assertEquals(0, diasUteis);
    }

    @Test
    void sameDiaShouldBeZero() {
        dataBaseInicio = LocalDate.of(2026, 6, 20); // Sabado
        dataBaseFinal = LocalDate.of(2026, 6, 20); // Sabado

        int diasUteis = diasUteisUtil.count(dataBaseInicio, dataBaseFinal);

        assertEquals(0, diasUteis);
    }

    // Testes `prazoAnos()`
    @Test
    void prazoAnosShouldBeCorrect() {
        double prazo = diasUteisUtil.prazoAnos(dataBaseInicio, dataBaseFinal);
        assertEquals(21.0 / 252.0, prazo, 0.001);
    }

    @Test
    void prazoAnosShouldNotReturnZero() {
        double prazo = diasUteisUtil.prazoAnos(dataBaseInicio, dataBaseFinal);
        assertNotEquals(0.0, prazo, 0.001);
    }
}
