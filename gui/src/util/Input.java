package util;

import exception.*;
import model.*;
import data.*;
import service.*;

import java.util.EnumSet;
import java.util.Scanner;

/** Console input helper. Every loop wraps parsing in try-catch so bad input never crashes the program. */
public class Input {
    private final Scanner sc = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            throw new IllegalStateException("Input closed");
        }
        return sc.nextLine().trim();
    }

    public void pause() {
        readLine("  Press Enter to continue...");
    }

    // ---------- text ----------
    public String readText(String prompt) {
        while (true) {
            try {
                String s = clean(readLine(prompt));
                if (s.isEmpty()) {
                    throw new InvalidInputException("This field cannot be empty.");
                }
                return s;
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    /** Returns null when the user just presses Enter (meaning "keep current"). */
    public String readOptionalText(String prompt) {
        String s = clean(readLine(prompt));
        return s.isEmpty() ? null : s;
    }

    private static String clean(String s) {
        return s.replace(",", " ").replace("|", " ").trim();
    }

    // ---------- integers ----------
    public static int parseInt(String raw, int min, int max) throws InvalidInputException {
        try {
            int v = Integer.parseInt(raw.trim());
            if (v < min || v > max) {
                throw new InvalidInputException("Enter a number from " + min + " to " + max + ".");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("'" + raw + "' is not a valid number.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                return parseInt(readLine(prompt), min, max);
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    public Integer readOptionalInt(String prompt, int min, int max) {
        while (true) {
            try {
                String raw = readLine(prompt);
                if (raw.isEmpty()) {
                    return null;
                }
                return parseInt(raw, min, max);
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    // ---------- decimals ----------
    public static double parseDouble(String raw, double min) throws InvalidInputException {
        try {
            double v = Double.parseDouble(raw.trim().replace("P", "").replace("p", ""));
            if (!Double.isFinite(v)) {
                throw new InvalidInputException("'" + raw + "' is not a valid number.");
            }
            if (v < min) {
                throw new InvalidInputException("Value must be at least " + min + ".");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("'" + raw + "' is not a valid number.");
        }
    }

    public double readDouble(String prompt, double min) {
        while (true) {
            try {
                return parseDouble(readLine(prompt), min);
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    public Double readOptionalDouble(String prompt, double min) {
        while (true) {
            try {
                String raw = readLine(prompt);
                if (raw.isEmpty()) {
                    return null;
                }
                return parseDouble(raw, min);
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    // ---------- yes / no ----------
    public boolean readYesNo(String prompt) {
        return readYesNo(prompt, null);
    }

    /** If current is not null, pressing Enter keeps it. */
    public boolean readYesNo(String prompt, Boolean current) {
        while (true) {
            String raw = readLine(prompt).toLowerCase();
            if (raw.isEmpty() && current != null) {
                return current;
            }
            if (raw.equals("y") || raw.equals("yes")) {
                return true;
            }
            if (raw.equals("n") || raw.equals("no")) {
                return false;
            }
            System.out.println("  ! Please answer y or n.");
        }
    }

    // ---------- enums ----------
    public <E extends Enum<E>> E readEnum(String prompt, E[] values, E current) {
        System.out.println(prompt);
        for (int i = 0; i < values.length; i++) {
            System.out.println("    [" + (i + 1) + "] " + values[i]);
        }
        while (true) {
            try {
                String keep = current != null ? " (Enter = keep " + current + ")" : "";
                String raw = readLine("  Choose" + keep + ": ");
                if (raw.isEmpty() && current != null) {
                    return current;
                }
                return values[parseInt(raw, 1, values.length) - 1];
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    public <E extends Enum<E>> EnumSet<E> readEnumSet(String prompt, Class<E> type, EnumSet<E> current) {
        E[] values = type.getEnumConstants();
        System.out.println(prompt);
        for (int i = 0; i < values.length; i++) {
            System.out.println("    [" + (i + 1) + "] " + values[i]);
        }
        while (true) {
            try {
                String keep = current != null ? ", Enter = keep " + current : "";
                String raw = readLine("  Numbers separated by spaces, A = all" + keep + ": ");
                if (raw.isEmpty() && current != null) {
                    return EnumSet.copyOf(current);
                }
                if (raw.equalsIgnoreCase("A")) {
                    return EnumSet.allOf(type);
                }
                EnumSet<E> set = EnumSet.noneOf(type);
                for (String token : raw.split("[ ;]+")) {
                    if (!token.isEmpty()) {
                        set.add(values[parseInt(token, 1, values.length) - 1]);
                    }
                }
                if (set.isEmpty()) {
                    throw new InvalidInputException("Pick at least one option.");
                }
                return set;
            } catch (InvalidInputException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }
}
