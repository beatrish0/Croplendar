package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;

public class HeavyRain extends Calamity {
    public HeavyRain(String id, LocalDate start, int days, boolean applied) {
        super(id, start, days, applied);
    }

    @Override
    public String getName() { return "Heavy rain"; }

    @Override
    public String getTypeCode() { return "HEAVYRAIN"; }

    /** 15% loss, or 25% when the crop is in its last 14 days and can rot in the field. */
    @Override
    public double applyEffect(Planting p, LocalDate on) {
        boolean nearHarvest = p.getDay(on) >= p.getGrowingDays() - 14;
        return reduce(p, nearHarvest ? 0.25 : 0.15);
    }
}
