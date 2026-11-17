package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

/** A scheduled farm job. Status is calculated from the due date and the saved completion flag. */
public abstract class Task {
    private final String id;
    private final String plantingId;
    private final String plotId;
    private final String owner;
    private final LocalDate dueDate;
    private boolean done;

    protected Task(String id, String plantingId, String plotId, String owner, LocalDate dueDate) {
        this.id = id;
        this.plantingId = plantingId;
        this.plotId = plotId;
        this.owner = owner;
        this.dueDate = dueDate;
    }

    public abstract String getDescription();

    /** Code saved in the data file: PLANT, WATER, FERTILIZE, PEST, HARVEST. */
    public abstract String getType();

    /** Harvest tasks override this: they are completed through Record Harvest. */
    public boolean canMarkManually() {
        return true;
    }

    public void markDone() {
        this.done = true;
    }

    public TaskStatus getStatus(LocalDate today) {
        if (done) {
            return TaskStatus.COMPLETED;
        }
        if (dueDate.isBefore(today)) {
            return TaskStatus.OVERDUE;
        }
        if (dueDate.equals(today)) {
            return TaskStatus.DUE_TODAY;
        }
        return TaskStatus.UPCOMING;
    }

    public String getId() { return id; }
    public String getPlantingId() { return plantingId; }
    public String getPlotId() { return plotId; }
    public String getOwner() { return owner; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isDone() { return done; }

    /** Used when loading saved data. */
    public void restoreDone(boolean done) {
        this.done = done;
    }
}

