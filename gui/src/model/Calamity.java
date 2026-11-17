package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

/** A simulated calamity scheduled by the admin. Each subclass lowers yield differently. */
public abstract class Calamity {
    private final String id;
    private final LocalDate startDate;
    private final int durationDays;
    private boolean applied;

    protected Calamity(String id, LocalDate startDate, int durationDays, boolean applied) {
        this.id = id;
        this.startDate = startDate;
        this.durationDays = durationDays;
        this.applied = applied;
    }

    public abstract String getName();

    /** Code saved in the data file. */
    public abstract String getTypeCode();

    /** Reduces the planting's expected yield and returns the kilograms lost. */
    public abstract double applyEffect(Planting planting, LocalDate on);

    protected double reduce(Planting planting, double rate) {
        double before = planting.getExpectedYieldKg();
        planting.loseYield(before * rate);
        return before - planting.getExpectedYieldKg();
    }

    public LocalDate getEndDate() { return startDate.plusDays(durationDays - 1L); }
    public String getId() { return id; }
    public LocalDate getStartDate() { return startDate; }
    public int getDurationDays() { return durationDays; }
    public boolean isApplied() { return applied; }
    public void markApplied() { this.applied = true; }
}
