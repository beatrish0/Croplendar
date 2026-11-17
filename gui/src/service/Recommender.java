package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.Month;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Ranks crops for a plot and month using the current RecommendationStrategy. */
public class Recommender {


    private RecommendationStrategy strategy;

    public Recommender(RecommendationStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(RecommendationStrategy strategy) {
        this.strategy = strategy;
    }

    public RecommendationStrategy getStrategy() {
        return strategy;
    }

    /** Sorts the catalog from best to worst so out-of-season crops remain available. */
    public List<Crop> rankCrops(Collection<Crop> crops, Plot plot, Month month) {
        List<Crop> list = new ArrayList<>(crops);
        Comparator<Crop> byScore = (a, b) -> Double.compare(
                strategy.score(b, plot, month), strategy.score(a, plot, month));
        Comparator<Crop> byMatch = (a, b) -> Double.compare(
                b.computeMatchScore(plot, month), a.computeMatchScore(plot, month));
        list.sort(byScore.thenComparing(byMatch).thenComparing(Crop::getName));
        return List.copyOf(list);
    }
}

