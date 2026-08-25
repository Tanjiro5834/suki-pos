package service;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;

import util.DBUtil;

public class ExportService {

    public Path exportAll() throws SQLException, IOException {
        Path dir = Paths.get("backups", LocalDate.now().toString());
        Files.createDirectories(dir);

        exportTable("product", dir.resolve("products.csv"));
        exportTable("sale", dir.resolve("sales.csv"));
        exportTable("sale_item", dir.resolve("sale_items.csv"));
        exportTable("customer", dir.resolve("customers.csv"));
        exportTable("utang_ledger", dir.resolve("utang_ledger.csv"));

        return dir;
    }

    private void exportTable(String tableName, Path outFile) throws SQLException, IOException {
        String sql = "SELECT * FROM " + tableName;
        try (Statement stmt = DBUtil.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql);
             PrintWriter writer = new PrintWriter(Files.newBufferedWriter(outFile))) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            StringBuilder header = new StringBuilder();
            for (int i = 1; i <= colCount; i++) {
                header.append(meta.getColumnName(i));
                if (i < colCount) header.append(",");
            }
            writer.println(header);

            while (rs.next()) {
                StringBuilder row = new StringBuilder();
                for (int i = 1; i <= colCount; i++) {
                    row.append(escapeCsv(rs.getString(i)));
                    if (i < colCount) row.append(",");
                }
                writer.println(row);
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}