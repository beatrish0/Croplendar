package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class WateringTask extends Task {
    public WateringTask(String id, String plantingId, String plotId, String owner, LocalDate due) {
        super(id, plantingId, plotId, owner, due);
    }

    @Override
    public String getDescription() { return "Water"; }

    @Override
    public String getType() { return "WATER"; }
}
