package model;

import exception.InvalidInputException;
import java.time.LocalDate;

/** Saved result of one planting. */
public class HarvestRecord extends Harvest {
    public HarvestRecord(String id, String planting, String owner, String crop, String cropName, String plot,
            String plotName, LocalDate date, double yield, double price, double cost, double loss)
            throws InvalidInputException {
        super(id, planting, owner, crop, cropName, plot, plotName, date, yield, price, cost, loss);
    }
}
