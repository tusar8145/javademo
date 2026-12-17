package com.example.demo.worker.emiimport;

import java.nio.file.Path;
import java.util.Iterator;
import java.util.stream.Stream;
import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.CellType;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.springframework.batch.infrastructure.item.support.AbstractItemCountingItemStreamItemReader;

// UserExcelReader er moto: ek ek kore row pore, koto row pora hoyeche Spring Batch hishab rakhe,
// tai restart e oi jayga theke shuru hoy.
public class EmiExcelReader extends AbstractItemCountingItemStreamItemReader<EmiRow> {

    private final Path file;
    private ReadableWorkbook workbook;
    private Stream<Row> rows;
    private Iterator<Row> iterator;

    public EmiExcelReader(Path file) {
        this.file = file;
        setName("emiExcelReader"); // ei naam diye position save hoy
    }

    @Override
    protected void doOpen() throws Exception {
        workbook = new ReadableWorkbook(file.toFile());
        rows = workbook.getFirstSheet().openStream(); // streaming: puro file memory te ane na
        iterator = rows.iterator();
    }

    @Override
    protected EmiRow doRead() {
        while (iterator.hasNext()) {
            Row row = iterator.next();
            if (row.getRowNum() == 1) {
                continue; // 1st row = header (user_id, amount, date), API age-i check koreche
            }

            String userId = cellText(row, 0);
            String amount = cellText(row, 1);
            String date = dateText(row, 2);
            if (userId.isEmpty() && amount.isEmpty() && date.isEmpty()) {
                continue; // faka row
            }
            return new EmiRow(row.getRowNum(), userId, amount, date);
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

    // Excel e date cell asole ekta number (1900 shal theke koto din, jemon 46027) + date format.
    // NUMBER hole date e convert kori ("2026-01-05"). Text hole ja lekha ache tai.
    private static String dateText(Row row, int index) {
        return row.getOptionalCell(index)
                .map(cell -> cell.getType() == CellType.NUMBER
                        ? cell.asDate().toLocalDate().toString()
                        : cell.getText().trim())
                .orElse("");
    }
}
