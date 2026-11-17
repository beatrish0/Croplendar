package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class HarvestTask extends Task {
    public HarvestTask(String id, String plantingId, String plotId, String owner, LocalDate due) {
        super(id, plantingId, plotId, owner, due);
    }

    @Override
    public String getDescription() { return "Harvest"; }

    @Override
    public String getType() { return "HARVEST"; }

    /** Harvest is finished through [5] Record Harvest, not by ticking the task. */
    @Override
    public boolean canMarkManually() { return false; }
}
