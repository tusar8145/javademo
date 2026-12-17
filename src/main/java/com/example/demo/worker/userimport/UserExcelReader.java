package com.example.demo.worker.userimport;

import java.nio.file.Path;
import java.util.Iterator;
import java.util.stream.Stream;
import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.springframework.batch.infrastructure.item.support.AbstractItemCountingItemStreamItemReader;

// Excel theke ek ek kore row pore. Parent class koto row pora hoyeche ta count kore
// ar protiti chunk er por DB te save kore. Restart hole oi jayga theke abar shuru kore.
public class UserExcelReader extends AbstractItemCountingItemStreamItemReader<UserRow> {

    private final Path file;
    private ReadableWorkbook workbook;
    private Stream<Row> rows;
    private Iterator<Row> iterator;

    public UserExcelReader(Path file) {
        this.file = file;
        setName("userExcelReader"); // ei naam diye position save hoy
    }

    @Override
    protected void doOpen() throws Exception {
        workbook = new ReadableWorkbook(file.toFile());
        rows = workbook.getFirstSheet().openStream(); // streaming: puro file memory te ane na
        iterator = rows.iterator();
    }

    @Override
    protected UserRow doRead() {
        while (iterator.hasNext()) {
            Row row = iterator.next();
            if (row.getRowNum() == 1) {
                continue; // 1st row = header (name, email), API age-i check koreche
            }

            String name = cellText(row, 0);
            String email = cellText(row, 1);
            if (name.isEmpty() && email.isEmpty()) {
                continue; // faka row
            }
            return new UserRow(name, email);
        }
        return null; // null mane file sesh
    }

    @Override
    protected void doClose() throws Exception {
        if (rows != null) {
            rows.close();
        }
        if (workbook != null) {
            workbook.close();
        }
    }

    private static String cellText(Row row, int index) {
        return row.getOptionalCell(index).map(Cell::getText).orElse("").trim();
    }
}
