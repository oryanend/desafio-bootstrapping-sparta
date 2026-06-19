package com.oryanend.desafiobootstrappingsparta.services.utils;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class FeriadoLoaderUtil {

    public List<LocalDate> load(Path path) throws IOException {
        List<LocalDate> feriados = new ArrayList<>();

        try (
                FileInputStream fis = new FileInputStream(path.toFile());
                Workbook workbook = new HSSFWorkbook(fis)
        ) {
            Sheet sheet = workbook.getSheetAt(0);

            DateTimeFormatter fmt1 = DateTimeFormatter.ofPattern("d/M/yyyy");
            DateTimeFormatter fmt2 = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Row row : sheet) {
                Cell cell = row.getCell(0);

                if (cell == null) {
                    continue;
                }

                LocalDate date = null;

                if (cell.getCellType() == CellType.NUMERIC) {
                    if (DateUtil.isCellDateFormatted(cell)) {
                        date = cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    } else {
                        // try interpreting numeric as Excel date serial
                        try {
                            date = DateUtil.getJavaDate(cell.getNumericCellValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                        } catch (Exception e) {
                            // ignore unparsable numeric
                        }
                    }
                } else if (cell.getCellType() == CellType.STRING) {
                    String txt = cell.getStringCellValue().trim();

                    if (txt.isEmpty()) {
                        continue;
                    }

                    // try multiple date formats
                    try {
                        date = LocalDate.parse(txt, fmt2);
                    } catch (DateTimeParseException e1) {
                        try {
                            date = LocalDate.parse(txt, fmt1);
                        } catch (DateTimeParseException e2) {
                            try {
                                date = LocalDate.parse(txt);
                            } catch (DateTimeParseException e3) {
                                // ignore unparsable string
                            }
                        }
                    }
                }

                if (date != null) {
                    feriados.add(date);
                }
            }
        }

        return feriados.stream().distinct().sorted().toList();
    }

    private List<LocalDate> loadHolidays() throws Exception {
        List<LocalDate> feriados = new FeriadoLoaderUtil().load(Path.of("src/main/resources/feriados.xls"));

        System.out.println("Quantidade: " + feriados.size());

        feriados.forEach(System.out::println);

        return feriados;
    }
}