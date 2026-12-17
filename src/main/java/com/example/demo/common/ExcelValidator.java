package com.example.demo.common;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// Sob Excel import (user, EMI) upload er somoy-i ei check gulo kore.
// Vul hole user sathe sathe 400 error pay, background job shuru-i hoy na.
@Component
public class ExcelValidator {

    // 1. File ta ache kina, ar .xlsx kina
    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw badRequest("File is empty");
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".xlsx")) {
            throw badRequest("Only .xlsx files are supported");
        }
    }

    // 2. Asol Excel file kina, ar 1st row e expected header ache kina (boro-choto haat er bhed nai).
    //    Shudhu 1st row pore, tai boro file holeo fast.
    //    Udahoron: validateHeader(file, "name", "email")
    public void validateHeader(Path file, String... expectedHeaders) {
        Optional<Row> header;
        try (ReadableWorkbook workbook = new ReadableWorkbook(file.toFile());
             Stream<Row> rows = workbook.getFirstSheet().openStream()) {
            header = rows.findFirst();
        } catch (Exception e) {
            throw badRequest("File is not a valid .xlsx Excel file");
        }

        String expected = String.join(" | ", expectedHeaders);
        if (header.isEmpty() || header.get().getRowNum() != 1) {
            throw badRequest("First row must be the header: " + expected);
        }

        List<String> found = new ArrayList<>();
        for (int i = 0; i < expectedHeaders.length; i++) {
            found.add(cellText(header.get(), i));
        }
        for (int i = 0; i < expectedHeaders.length; i++) {
            if (!found.get(i).equalsIgnoreCase(expectedHeaders[i])) {
                throw badRequest("First row must be the header: " + expected
                        + " (found: " + String.join(" | ", found) + ")");
            }
        }
    }

    private static String cellText(Row row, int index) {
        return row.getOptionalCell(index).map(Cell::getText).orElse("").trim();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
