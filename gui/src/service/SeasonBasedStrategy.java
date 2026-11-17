package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.Month;

/** Puts crops that suit the planting season first. */
public class SeasonBasedStrategy implements RecommendationStrategy {
    @Override
    public double score(Crop crop, Plot plot, Month month) {
        return crop.seasonScore(month) * 2 + crop.computeMatchScore(plot, month);
    }

    @Override
    public String getName() { return "Season-based"; }
}
