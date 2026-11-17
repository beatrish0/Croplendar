package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;
import java.time.Month;

/** Philippine agricultural seasons: Wet (Jun-Nov) and Dry (Dec-May). */
public enum Season {
    DRY("Dry"), WET("Wet");

    private final String label;

    Season(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Season of(Month month) {
        int m = month.getValue();
        return (m >= 6 && m <= 11) ? WET : DRY;
    }

    /** Returns {start, end} of the season that contains the given date. */
    public static LocalDate[] range(LocalDate d) {
        int y = d.getYear();
        int m = d.getMonthValue();
        if (m >= 6 && m <= 11) {
            return new LocalDate[]{LocalDate.of(y, 6, 1), LocalDate.of(y, 11, 30)};
        }
        if (m == 12) {
            return new LocalDate[]{LocalDate.of(y, 12, 1), LocalDate.of(y + 1, 5, 31)};
        }
        return new LocalDate[]{LocalDate.of(y - 1, 12, 1), LocalDate.of(y, 5, 31)};
    }

    @Override
    public String toString() {
        return label;
    }
}
