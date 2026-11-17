package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class FertilizingTask extends Task {
    public FertilizingTask(String id, String plantingId, String plotId, String owner, LocalDate due) {
        super(id, plantingId, plotId, owner, due);
    }

    @Override
    public String getDescription() { return "Fertilize"; }

    @Override
    public String getType() { return "FERTILIZE"; }
}
