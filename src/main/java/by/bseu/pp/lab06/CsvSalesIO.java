package by.bseu.pp.lab06;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public final class CsvSalesIO {
    public static final String HEADER = "id;date;customer;category;amount";
    private CsvSalesIO() { }
    /** TODO 2. Ровно пять полей. split с -1 сохраняет пустое последнее поле. */
    public static Sale parseLine(String line, int lineNumber) {
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            throw new DataFormatException("CSV строка " + lineNumber + ": неверное количество полей");
        }

        String id = parts[0];
        String dateStr = parts[1];
        String customer = parts[2];
        String category = parts[3];
        String amountStr = parts[4];

        // Разрешаем 0, 12.50, 1.0E20 и т.д.
        if (!amountStr.matches("[0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?")) {
            throw new DataFormatException("CSV строка " + lineNumber + ": amount: некорректная сумма");
        }

        try {
            LocalDate date = DateParser.parseDate(dateStr);
            double amount = Double.parseDouble(amountStr);
            return new Sale(id, date, customer, category, amount);
        } catch (Exception e) {
            // ВАЖНО: добавляем номер строки к ЛЮБОЙ ошибке (даже если она пришла из DateParser)
            if (e instanceof DataFormatException) {
                throw new DataFormatException("CSV строка " + lineNumber + ": " + e.getMessage());
            }
            throw new DataFormatException("CSV строка " + lineNumber + ": " + e.getMessage());
        }
    }
    /** TODO 3. UTF-8, обязательный заголовок, BOM допустим только перед заголовком.
     * Пустые строки пропускаются. При ошибке импорт целиком отклоняется. */
    public static List<Sale> read(Path path) throws IOException {
        Checks.path(path);
        List<Sale> result = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new DataFormatException("CSV строка 1: пустой файл");
            }
            if (header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (!header.equals(HEADER)) {
                throw new DataFormatException("CSV строка 1: неверный заголовок");
            }

            String line;
            int lineNumber = 2;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    result.add(parseLine(line, lineNumber));
                }
                lineNumber++;
            }
        }
        return result;
    }
    /** TODO 4. Проверки до открытия файла. Создать папки, перезаписать файл в UTF-8.
     * Дата ISO, сумма через Double.toString, порядок и повторы сохраняются. */
    public static void write(Path path, List<Sale> sales) throws IOException {
        Checks.path(path);
        Checks.sales(sales);

        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (Sale sale : sales) {
                writer.write(sale.getId() + ";" +
                        sale.getDate().toString() + ";" +
                        sale.getCustomer() + ";" +
                        sale.getCategory() + ";" +
                        Double.toString(sale.getAmount()));
                writer.newLine();
            }
        }
    }
}
