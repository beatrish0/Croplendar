package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class PestInspectionTask extends Task {
    public PestInspectionTask(String id, String plantingId, String plotId, String owner, LocalDate due) {
        super(id, plantingId, plotId, owner, due);
    }

    @Override
    public String getDescription() { return "Pest check"; }

    @Override
    public String getType() { return "PEST"; }
}
