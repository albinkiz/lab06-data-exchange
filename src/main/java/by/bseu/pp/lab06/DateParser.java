package by.bseu.pp.lab06;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
public final class DateParser {
    private DateParser() {
    }

    private static final DateTimeFormatter RU_STRICT = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            throw new DataFormatException("date: дата не может быть пустой");
        }

        try {
            if (text.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
            } else if (text.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
                return LocalDate.parse(text, RU_STRICT);
            } else {
                throw new DataFormatException("date: неизвестный формат даты");
            }
        } catch (DateTimeParseException e) {
            throw new DataFormatException("date: невозможная календарная дата, причина: " + e.getMessage());
        }
    }
}