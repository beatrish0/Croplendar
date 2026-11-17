package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Profit per crop for the current season, with a simple text bar chart. */
public class ProfitPerCropReport extends Report {

    public ProfitPerCropReport(Database db, String owner) {
        super(db, owner);
    }

    @Override
    public String getTitle() {
        return "Profit per crop";
    }

    @Override
    public String generate() {
        HashMap<String, Double> profit = new HashMap<>();
        for (Harvest h : seasonHarvests()) {
            profit.merge(h.getCropName(), h.computeProfit(), Double::sum);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\n Profit per crop:\n");
        if (profit.isEmpty()) {
            sb.append("  (no harvests recorded this season)\n");
            return sb.toString();
        }
        List<Map.Entry<String, Double>> entries = new ArrayList<>(profit.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        double max = entries.get(0).getValue();
        for (Map.Entry<String, Double> e : entries) {
            sb.append(String.format("  %-12s %s  %s%n", e.getKey(), Fmt.money(e.getValue(), 8),
                    Fmt.bar(e.getValue(), max, 8)));
        }
        return sb.toString();
    }
}
