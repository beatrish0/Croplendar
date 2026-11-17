package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/** Crop data managed by the admin. Fields are private; setters validate. */
public abstract class Crop {
    private final String id;
    private String name;
    private EnumSet<Month> months;
    private int wateringInterval = 4;

    public abstract Category getCategory();
    public abstract TaskRules getTaskRules();

    public EnumSet<Month> getMonths() { return EnumSet.copyOf(months); }
    public int getWateringInterval() { return wateringInterval; }

    public void setMonths(Set<Month> value) throws InvalidInputException {
        if (value == null || value.isEmpty()) throw new InvalidInputException("Select at least one month.");
        months = EnumSet.copyOf(value);
    }

    public void setWateringInterval(int value) throws InvalidInputException {
        if (value < 1 || value > 3660) throw new InvalidInputException("Enter a watering interval from 1 to 3660 days.");
        wateringInterval = value;
    }
    private int growingDays;
    private EnumSet<Season> seasons;
    private EnumSet<SoilType> soils;
    private boolean needsIrrigation;
    private double yieldPerHa;   // kg per hectare
    private double pricePerKg;   // pesos
    private double costPerHa;    // pesos

    protected Crop(String id, String name, int growingDays, Set<Season> seasons, Set<SoilType> soils,
                boolean needsIrrigation, double yieldPerHa, double pricePerKg, double costPerHa)
            throws InvalidInputException {
        this.id = id;
        setName(name);
        setGrowingDays(growingDays);
        setSeasons(seasons);
        months = EnumSet.noneOf(Month.class);
        for (Month month : Month.values()) if (seasons.contains(Season.of(month))) months.add(month);
        setSoils(soils);
        this.needsIrrigation = needsIrrigation;
        setYieldPerHa(yieldPerHa);
        setPricePerKg(pricePerKg);
        setCostPerHa(costPerHa);
    }

    // ---------- scoring ----------
    /** 40 points if the crop suits the season of the planting month, else 0. */
    public double seasonScore(Month month) {
        return months.contains(month) ? 40 : 0;
    }

    /** 40 points if the crop suits the plot's soil, else 0. */
    public double soilScore(Plot plot) {
        return soils.contains(plot.getSoil()) ? 40 : 0;
    }

    /** 20 points if the plot's water supply meets the crop's needs, else 0. */
    public double waterScore(Plot plot) {
        return (!needsIrrigation || plot.getWater() == WaterSource.IRRIGATED) ? 20 : 0;
    }

    /** Match percentage (0-100) of this crop for a plot and planting month. */
    public double computeMatchScore(Plot plot, Month month) {
        return seasonScore(month) + soilScore(plot) + waterScore(plot);
    }

    public double expectedYield(Plot plot) {
        return yieldPerHa * plot.getSizeHa();
    }

    public double estimatedProfit(Plot plot) {
        return (yieldPerHa * pricePerKg - costPerHa) * plot.getSizeHa();
    }

    // ---------- getters ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public int getGrowingDays() { return growingDays; }
    public EnumSet<Season> getSeasons() { return EnumSet.copyOf(seasons); }
    public EnumSet<SoilType> getSoils() { return EnumSet.copyOf(soils); }
    public boolean needsIrrigation() { return needsIrrigation; }
    public double getYieldPerHa() { return yieldPerHa; }
    public double getPricePerKg() { return pricePerKg; }
    public double getCostPerHa() { return costPerHa; }

    // ---------- validating setters ----------
    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Crop name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setGrowingDays(int days) throws InvalidInputException {
        if (days < 1 || days > 3660) {
            throw new InvalidInputException("Growing days must be between 1 and 3660.");
        }
        this.growingDays = days;
    }

    public void setSeasons(Set<Season> s) throws InvalidInputException {
        if (s == null || s.isEmpty()) {
            throw new InvalidInputException("A crop needs at least one suitable season.");
        }
        this.seasons = EnumSet.copyOf(s);
    }

    public void setSoils(Set<SoilType> s) throws InvalidInputException {
        if (s == null || s.isEmpty()) {
            throw new InvalidInputException("A crop needs at least one suitable soil type.");
        }
        this.soils = EnumSet.copyOf(s);
    }

    public void setNeedsIrrigation(boolean v) {
        this.needsIrrigation = v;
    }

    public void setYieldPerHa(double v) throws InvalidInputException {
        if (!Double.isFinite(v) || v <= 0 || v > 1e12) {
            throw new InvalidInputException("Expected yield must be more than zero.");
        }
        this.yieldPerHa = v;
    }

    public void setPricePerKg(double v) throws InvalidInputException {
        if (!Double.isFinite(v) || v <= 0 || v > 1e12) {
            throw new InvalidInputException("Price must be more than zero.");
        }
        this.pricePerKg = v;
    }

    public void setCostPerHa(double v) throws InvalidInputException {
        if (!Double.isFinite(v) || v < 0 || v > 1e12) {
            throw new InvalidInputException("Cost cannot be negative.");
        }
        this.costPerHa = v;
    }
}

