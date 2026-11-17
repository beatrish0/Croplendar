package util;

import exception.*;
import model.*;
import data.*;
import service.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Small formatting helpers for the console output. */
public final class Fmt {
    public static final String BAR = "==========================================";
    public static final String LINE = "------------------------------------------";

    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MEDIUM = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d", Locale.ENGLISH);

    private Fmt() {
    }

    public static String longDate(LocalDate d) {
        return LONG.format(d);
    }

    public static String mediumDate(LocalDate d) {
        return MEDIUM.format(d);
    }

    public static String shortDate(LocalDate d) {
        return SHORT.format(d);
    }

    /** "Nov 15-16" or "Nov 30 - Dec 2". */
    public static String range(LocalDate a, LocalDate b) {
        if (a.equals(b)) {
            return shortDate(a);
        }
        if (a.getMonth() == b.getMonth()) {
            return SHORT.format(a) + "-" + DAY.format(b);
        }
        return shortDate(a) + " - " + shortDate(b);
    }

    /** Pesos with thousands separator, padded so columns line up: "P  3,200". */
    public static String money(double v, int width) {
        return String.format("P %," + width + ".0f", v);
    }

    public static String money(double v) {
        return String.format("P %,.0f", v);
    }

    /** A bar of '#' proportional to value/max. */
    public static String bar(double value, double max, int width) {
        if (max <= 0 || value <= 0) {
            return "";
        }
        int n = (int) Math.round(value / max * width);
        return "#".repeat(Math.max(1, n));
    }

    /** Progress bar like #####----- */
    public static String progress(int day, int total, int width) {
        int filled = total <= 0 ? 0 : (int) Math.round((double) day / total * width);
        filled = Math.max(0, Math.min(width, filled));
        return "#".repeat(filled) + "-".repeat(width - filled);
    }
}
