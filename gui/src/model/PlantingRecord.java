package model;

import java.time.LocalDate;

/** Saved planting, including the original financial estimate. */
public class PlantingRecord extends Planting {
    public PlantingRecord(String id, String owner, String plot, String plotName, String crop, String cropName,
            LocalDate start, int days, double yield, double lost, double price, double cost, PlantingStatus status) {
        super(id, owner, plot, plotName, crop, cropName, start, days, yield, lost, price, cost, status);
    }
}
