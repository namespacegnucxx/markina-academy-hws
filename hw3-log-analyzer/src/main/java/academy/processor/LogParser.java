package academy.processor;

import academy.model.LogEntry;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogParser {

    private static final Logger log = LoggerFactory.getLogger(LogParser.class);

    private static final Pattern LOG_PATTERN = Pattern.compile(
            ".*\\[(?<datetime>[^]]+)]\\s+\"(?<method>[A-Z]+)\\s+(?<resource>\\S+)\\s+(?<protocol>[^\"]+)\"\\s+(?<status>\\d{3})\\s+(?<size>\\S+).*");

    private static final DateTimeFormatter LOG_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    public LogEntry parse(String line) {
        Matcher m = LOG_PATTERN.matcher(line);
        if (!m.matches()) {
            log.warn("Malformed log line skipped");
            return null;
        }

        String datetimeRaw = m.group("datetime");
        LocalDate date = parseDate(datetimeRaw);

        String resource = m.group("resource");
        String protocol = m.group("protocol");

        if (date == null || resource == null || protocol == null) {
            log.warn("Incomplete log entry skipped");
            return null;
        }

        int status;
        try {
            status = Integer.parseInt(m.group("status"));
        } catch (NumberFormatException e) {
            log.warn("Invalid status in log line skipped");
            return null;
        }

        long size = parseSize(m.group("size"));

        return new LogEntry(resource, status, size, date, protocol);
    }

    private LocalDate parseDate(String s) {
        try {
            return LOG_DATE_FORMATTER.parse(s, LocalDate::from);
        } catch (Exception e) {
            return null;
        }
    }

    private long parseSize(String s) {
        if ("-".equals(s)) return 0;
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
