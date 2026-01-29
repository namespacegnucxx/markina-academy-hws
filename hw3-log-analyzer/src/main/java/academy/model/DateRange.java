package academy.model;

import java.time.LocalDate;

public record DateRange(LocalDate from, LocalDate to) {
    public boolean contains(LocalDate date) {
        return isAfter(date, from) && isBefore(date, to);
    }

    private boolean isAfter(LocalDate date, LocalDate from) {
        return from == null || !from.isAfter(date);
    }

    private boolean isBefore(LocalDate date, LocalDate to) {
        return to == null || !to.isBefore(date);
    }
}
