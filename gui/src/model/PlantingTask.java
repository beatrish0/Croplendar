package model;

import java.time.LocalDate;

public class PlantingTask extends Task {
    public PlantingTask(String id, String planting, String plot, String owner, LocalDate due) {
        super(id, planting, plot, owner, due);
    }

    @Override public String getDescription() { return "Plant crop"; }
    @Override public String getType() { return "PLANT"; }
}
