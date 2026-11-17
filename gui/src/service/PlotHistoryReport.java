package service;

import exception.*;
import model.*;
import data.*;
import util.*;

/** Every planting that was ever made on each plot, with its profit once harvested. */
public class PlotHistoryReport extends Report {

    public PlotHistoryReport(Database db, String owner) {
        super(db, owner);
    }

    @Override
    public String getTitle() {
        return "PLOT HISTORY";
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder("\n--- PLOT HISTORY ---\n");
        boolean any = false;
        for (Plot plot : db.getPlots()) {
            if (owner != null && !owner.equals(plot.getOwner())) {
                continue;
            }
            sb.append(String.format(" %s (%.1f ha, %s, %s)%n", plot.getName(), plot.getSizeHa(),
                    plot.getSoil(), plot.getWater()));
            boolean has = false;
            for (Planting p : db.getPlantings()) {
                if (!p.getPlotId().equals(plot.getId())) {
                    continue;
                }
                has = true;
                any = true;
                String result;
                if (p.isActive()) {
                    result = "growing (Day " + p.getDay(db.getToday()) + "/" + p.getGrowingDays() + ")";
                } else {
                    result = "harvested";
                    for (Harvest h : db.getHarvests()) {
                        if (h.getPlantingId().equals(p.getId())) {
                            result = "harvested " + Fmt.mediumDate(h.getDate()) + ", profit "
                                    + Fmt.money(h.computeProfit());
                        }
                    }
                }
                sb.append(String.format("   %-12s planted %s - %s%n", p.getCropName(),
                        Fmt.mediumDate(p.getStartDate()), result));
            }
            if (!has) {
                sb.append("   (nothing planted yet)\n");
            }
        }
        if (!any && sb.indexOf("(nothing") < 0) {
            sb.append(" (no plots)\n");
        }
        return sb.toString();
    }
}
