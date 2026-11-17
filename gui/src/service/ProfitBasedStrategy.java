package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.Month;

/** Ranks by estimated profit for the selected plot size. */
public class ProfitBasedStrategy implements RecommendationStrategy {
    @Override
    public double score(Crop crop, Plot plot, Month month) {
        return crop.estimatedProfit(plot);
    }

    @Override
    public String getName() { return "Profit-based"; }
}

