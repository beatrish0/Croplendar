package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.Month;

/** Strategy pattern: a changeable rule for ranking crops. Higher score = better. */
public interface RecommendationStrategy {
    double score(Crop crop, Plot plot, Month month);

    String getName();
}
