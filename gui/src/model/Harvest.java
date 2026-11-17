package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

/** Actual harvest result. Profit is computed, never typed in. */
public class Harvest {
    private final String id;
    private final String plantingId;
    private final String owner;
    private final String cropId;
    private final String cropName;
    private final String plotId;
    private final String plotName;
    private final LocalDate date;
    private final double yieldKg;
    private final double pricePerKg;
    private final double cost;
    private final double calamityLoss; // pesos lost because of calamities

    public Harvest(String id, String plantingId, String owner, String cropId, String cropName,
                   String plotId, String plotName, LocalDate date, double yieldKg, double pricePerKg,
                   double cost, double calamityLoss) throws InvalidInputException {
        if (yieldKg < 0 || pricePerKg < 0 || cost < 0 || calamityLoss < 0) {
            throw new InvalidInputException("Yield, price and cost cannot be negative.");
        }
        this.id = id;
        this.plantingId = plantingId;
        this.owner = owner;
        this.cropId = cropId;
        this.cropName = cropName;
        this.plotId = plotId;
        this.plotName = plotName;
        this.date = date;
        this.yieldKg = yieldKg;
        this.pricePerKg = pricePerKg;
        this.cost = cost;
        this.calamityLoss = calamityLoss;
    }

    public double getRevenue() {
        return yieldKg * pricePerKg;
    }

    /** Revenue minus cost. */
    public double computeProfit() {
        return getRevenue() - cost;
    }

    public String getId() { return id; }
    public String getPlantingId() { return plantingId; }
    public String getOwner() { return owner; }
    public String getCropId() { return cropId; }
    public String getCropName() { return cropName; }
    public String getPlotId() { return plotId; }
    public String getPlotName() { return plotName; }
    public LocalDate getDate() { return date; }
    public double getYieldKg() { return yieldKg; }
    public double getPricePerKg() { return pricePerKg; }
    public double getCost() { return cost; }
    public double getCalamityLoss() { return calamityLoss; }
}
