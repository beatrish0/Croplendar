package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class Drought extends Calamity {
    public Drought(String id, LocalDate start, int days, boolean applied) {
        super(id, start, days, applied);
    }

    @Override
    public String getName() { return "Drought"; }

    @Override
    public String getTypeCode() { return "DROUGHT"; }

    /** 25% loss, or 35% when the crop is young (first 30 days) and still has shallow roots. */
    @Override
    public double applyEffect(Planting p, LocalDate on) {
        double rate = p.getDay(on) < 30 ? 0.35 : 0.25;
        return reduce(p, rate);
    }
}
