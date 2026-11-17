package service;

import model.Crop;
import model.Plot;
import java.time.Month;

public class BestOverallStrategy implements RecommendationStrategy {
    public String getName() { return "Best overall"; }
    public double score(Crop crop, Plot plot, Month month) { return crop.computeMatchScore(plot, month); }
}

