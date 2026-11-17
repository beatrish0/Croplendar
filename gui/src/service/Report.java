package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Base class of all reports. owner == null means "all farmers". */
public abstract class Report {
    protected final Database db;
    protected final String owner;

    protected Report(Database db, String owner) {
        this.db = db;
        this.owner = owner;
    }

    public abstract String getTitle();

    /** Builds the report text. */
    public abstract String generate();

    /** Harvests recorded during the current season. */
    protected List<Harvest> seasonHarvests() {
        LocalDate[] range = Season.range(db.getToday());
        List<Harvest> list = new ArrayList<>();
        for (Harvest h : db.getHarvests()) {
            boolean mine = owner == null || owner.equals(h.getOwner());
            boolean inSeason = !h.getDate().isBefore(range[0]) && !h.getDate().isAfter(range[1]);
            if (mine && inSeason) {
                list.add(h);
            }
        }
        return List.copyOf(list);
    }
}

