package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.util.List;

/** Total revenue, cost, net profit and calamity losses for the current season. */
public class SeasonSummaryReport extends Report {
    private final String heading;

    public SeasonSummaryReport(Database db, String owner) {
        this(db, owner, "REPORTS (This season)");
    }

    public SeasonSummaryReport(Database db, String owner, String heading) {
        super(db, owner);
        this.heading = heading;
    }

    @Override
    public String getTitle() {
        return heading;
    }

    @Override
    public String generate() {
        double revenue = 0, cost = 0, losses = 0;
        List<Harvest> list = seasonHarvests();
        for (Harvest h : list) {
            revenue += h.getRevenue();
            cost += h.getCost();
            losses += h.getCalamityLoss();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- ").append(heading).append(" ---\n");
        sb.append(" Total revenue:   ").append(Fmt.money(revenue, 8)).append('\n');
        sb.append(" Total cost:      ").append(Fmt.money(cost, 8)).append('\n');
        sb.append(" Net profit:      ").append(Fmt.money(revenue - cost, 8)).append('\n');
        sb.append(" Calamity losses: ").append(Fmt.money(losses, 8)).append('\n');
        return sb.toString();
    }
}
