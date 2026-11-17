package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class Typhoon extends Calamity {
    public Typhoon(String id, LocalDate start, int days, boolean applied) {
        super(id, start, days, applied);
    }

    @Override
    public String getName() { return "Typhoon"; }

    @Override
    public String getTypeCode() { return "TYPHOON"; }

    /** Strong winds destroy 35% of the expected yield. */
    @Override
    public double applyEffect(Planting p, LocalDate on) {
        return reduce(p, 0.35);
    }
}
