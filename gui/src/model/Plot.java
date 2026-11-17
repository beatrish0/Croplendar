package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

/** One farm plot. Size is validated; status changes only via startPlanting() and finishHarvest(). */
public class Plot {
    private final String id;
    private final String owner;
    private String name;
    private double sizeHa;
    private SoilType soil;
    private WaterSource water;
    private PlotStatus status;
    private String activePlantingId;

    public Plot(String id, String owner, String name, double sizeHa, SoilType soil, WaterSource water)
            throws InvalidInputException {
        this(id, owner, name, sizeHa, soil, water, PlotStatus.FREE, null);
    }

    /** Full constructor used when loading saved data. */
    public Plot(String id, String owner, String name, double sizeHa, SoilType soil, WaterSource water,
                PlotStatus status, String activePlantingId) throws InvalidInputException {
        this.id = id;
        this.owner = owner;
        setName(name);
        setSizeHa(sizeHa);
        setSoil(soil);
        setWater(water);
        this.status = status;
        this.activePlantingId = activePlantingId;
    }

    /** A plot stays occupied until its harvest is recorded, no matter which date is asked about. */
    public boolean isAvailable(LocalDate date) {
        return status == PlotStatus.FREE;
    }

    public void startPlanting(String plantingId) throws PlotConflictException {
        if (status != PlotStatus.FREE) {
            throw new PlotConflictException("'" + name + "' already has an active planting.");
        }
        this.status = PlotStatus.ACTIVE;
        this.activePlantingId = plantingId;
    }

    public void finishHarvest() {
        this.status = PlotStatus.FREE;
        this.activePlantingId = null;
    }

    public String getId() { return id; }
    public String getOwner() { return owner; }
    public String getName() { return name; }
    public double getSizeHa() { return sizeHa; }
    public SoilType getSoil() { return soil; }
    public WaterSource getWater() { return water; }
    public PlotStatus getStatus() { return status; }
    public String getActivePlantingId() { return activePlantingId; }

    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Plot name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setSizeHa(double sizeHa) throws InvalidInputException {
        if (!Double.isFinite(sizeHa) || sizeHa <= 0 || sizeHa > 1e12) {
            throw new InvalidInputException("Plot size must be more than zero.");
        }
        this.sizeHa = sizeHa;
    }

    public void setSoil(SoilType soil) throws InvalidInputException {
        if (soil == null) {
            throw new InvalidInputException("Soil type is required.");
        }
        this.soil = soil;
    }

    public void setWater(WaterSource water) throws InvalidInputException {
        if (water == null) {
            throw new InvalidInputException("Water source is required.");
        }
        this.water = water;
    }
}

