package academy.validation;

import academy.model.DateRange;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DateValidator {

    private static final Logger log = LoggerFactory.getLogger(DateValidator.class);
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String FROM = "from";
    private static final String TO = "to";

    public DateRange validateAndResolve(String fromDate, String toDate) {
        LocalDate from = parseDate(fromDate, FROM);
        LocalDate to = parseDate(toDate, TO);

        if (from != null && to != null && to.isBefore(from)) {
            log.error("'from' date {} is after 'to' date {}", from, to);
            throw new IllegalArgumentException("'from' date must be before 'to' date");
        }

        return new DateRange(from, to);
    }

    private LocalDate parseDate(String date, String name) {
        if (date == null || date.isBlank()) return null;
        try {
            return LocalDate.parse(date.trim(), ISO_DATE);
        } catch (DateTimeParseException e) {
            log.error("Invalid {} date: {}", name, date, e);
            throw new IllegalArgumentException("Invalid " + name + " date: " + date, e);
        }
    }
}
