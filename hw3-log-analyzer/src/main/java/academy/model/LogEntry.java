package academy.model;

import java.time.LocalDate;

public record LogEntry(String resource, int status, long responseSize, LocalDate date, String protocol) {}
