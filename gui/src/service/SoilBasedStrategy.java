package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.Month;

/** Puts crops that suit the plot's soil first. */
public class SoilBasedStrategy implements RecommendationStrategy {
    @Override
    public double score(Crop crop, Plot plot, Month month) {
        return crop.soilScore(plot) * 2 + crop.computeMatchScore(plot, month);
    }

    @Override
    public String getName() { return "Soil-based"; }
}
