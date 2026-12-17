package com.example.demo.userimport;

import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// Upload er somoy-i file check kore. Vul hole user sathe sathe 400 error pay,
// background job shuru-i hoy na.
@Component
public class UserImportValidator {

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

    // 2. Asol Excel file kina, ar 1st row e "name | email" header ache kina.
    //    Shudhu 1st row pore, tai boro file holeo fast.
    public void validateHeader(Path file) {
        Optional<Row> header;
        try (ReadableWorkbook workbook = new ReadableWorkbook(file.toFile());
             Stream<Row> rows = workbook.getFirstSheet().openStream()) {
            header = rows.findFirst();
        } catch (Exception e) {
            throw badRequest("File is not a valid .xlsx Excel file");
        }

        if (header.isEmpty() || header.get().getRowNum() != 1) {
            throw badRequest("First row must be the header: name | email");
        }
        String col1 = cellText(header.get(), 0);
        String col2 = cellText(header.get(), 1);
        if (!col1.equalsIgnoreCase("name") || !col2.equalsIgnoreCase("email")) {
            throw badRequest("First row must be the header: name | email (found: " + col1 + " | " + col2 + ")");
        }
    }

    private static String cellText(Row row, int index) {
        return row.getOptionalCell(index).map(Cell::getText).orElse("").trim();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
