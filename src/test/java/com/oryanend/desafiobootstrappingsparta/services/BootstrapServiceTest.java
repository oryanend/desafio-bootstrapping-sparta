package com.oryanend.desafiobootstrappingsparta.services;

import com.oryanend.desafiobootstrappingsparta.entities.Bond;
import com.oryanend.desafiobootstrappingsparta.entities.ResultadoBootstrap;
import com.oryanend.desafiobootstrappingsparta.entities.PontoCurva;
import com.oryanend.desafiobootstrappingsparta.services.utils.AnbimaParserUtil;
import com.oryanend.desafiobootstrappingsparta.services.utils.FeriadoLoaderUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.LTN;
import static com.oryanend.desafiobootstrappingsparta.entities.enums.BondType.NTN_F;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class BootstrapServiceTest {
    @Autowired
    private BootstrapService service;

    private ResultadoBootstrap result;

    private LocalDate dataBase;

    private List<Bond> bondsExample;

    @BeforeEach
    void setUp() throws Exception {
        dataBase = LocalDate.of(2026, 6, 1);

        bondsExample = List.of(
                new Bond(LTN, dataBase, LocalDate.of(2026, 7, 1), 0.143798, 988.866252),
                new Bond(LTN, dataBase, LocalDate.of(2026, 10, 1), 0.140034, 956.259296),
                new Bond(NTN_F, dataBase, LocalDate.of(2027, 1, 1), 0.140521, 1019.143414)
        );

        result = service.bootstrap(bondsExample, dataBase, loadHolidays());
    }

    @Test
    void bootstrapShouldReturnCorrectDataBase() {
        assertEquals(dataBase, result.getDataBase());
    }

    @Test
    void bootstrapShouldReturnThreePontoCurvas() {
        assertEquals(3, result.getPontosDeCurva().size());
    }

    @Test
    void firstPontoCurvaShouldHaveCorrectDate() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(0);

        assertEquals(LocalDate.of(2026, 7, 1), PontoCurva.getDataVertice());
    }

    @Test
    void secondPontoCurvaShouldHaveCorrectDate() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(1);

        assertEquals(LocalDate.of(2026, 10, 1), PontoCurva.getDataVertice());
    }

    @Test
    void thirdPontoCurvaShouldHaveCorrectDate() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(2);

        assertEquals(LocalDate.of(2027, 1, 1), PontoCurva.getDataVertice());
    }

    @Test
    void firstPontoCurvaShouldHaveCorrectBusinessDays() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(0);

        assertEquals(21, PontoCurva.getDiasUteis());
    }

    @Test
    void secondPontoCurvaShouldHaveCorrectBusinessDays() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(1);

        assertEquals(86, PontoCurva.getDiasUteis());
    }

    @Test
    void firstPontoCurvaShouldHaveCorrectDiscountFactor() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(0);

        assertEquals(0.988866, PontoCurva.getFatorDesconto(), 1e-4);
    }

    @Test
    void secondPontoCurvaShouldHaveCorrectDiscountFactor() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(1);

        assertEquals(0.956259, PontoCurva.getFatorDesconto(), 1e-4);
    }

    @Test
    void thirdPontoCurvaShouldHaveCorrectDiscountFactor() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(2);

        assertEquals(0.925696, PontoCurva.getFatorDesconto(), 1e-4);
    }

    @Test
    void firstPontoCurvaShouldHaveCorrectSpotRate() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(0);

        assertEquals(0.143798, PontoCurva.getTaxaSpot(), 1e-4);
    }

    @Test
    void secondPontoCurvaShouldHaveCorrectSpotRate() {
        PontoCurva PontoCurva = result.getPontosDeCurva().get(1);

        assertEquals(0.140034, PontoCurva.getTaxaSpot(), 1e-4);
    }

    @Test
    void ltnJulySpotRateShouldMatchIndicativeRate() {
        assertEquals(bondsExample.get(0).getTaxaIndicativa(), result.getPontosDeCurva().get(0).getTaxaSpot(), 1e-4);
    }

    @Test
    void ltnOctoberSpotRateShouldMatchIndicativeRate() {
        assertEquals(bondsExample.get(1).getTaxaIndicativa(), result.getPontosDeCurva().get(1).getTaxaSpot(), 1e-4);
    }

    @Test
    void bootstrapShouldGenerateNearZeroRepricingError() {
        assertTrue(result.getErroReprecificacao() < 1e-4);
    }

    @Test
    void bootstrapFromAnbimaFileShouldGenerateCurveSuccessfully() throws Exception {
        Path anbimaPath = resourcePath("example_anbima.txt");
        Path holidaysPath = resourcePath("feriados_2026.xls");

        var parseResult = new AnbimaParserUtil().parse(anbimaPath);
        var holidays = new FeriadoLoaderUtil().load(holidaysPath);

        ResultadoBootstrap resultadoBootstrap = service.bootstrap(
                parseResult.getBonds(),
                parseResult.getDataBase(),
                holidays
        );

        assertTrue(resultadoBootstrap.getErroReprecificacao() < 1e-4);
    }

    private List<LocalDate> loadHolidays() throws Exception {
        return new FeriadoLoaderUtil().load(resourcePath("feriados_2026.xls"));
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