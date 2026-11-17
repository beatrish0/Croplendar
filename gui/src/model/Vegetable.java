package model;

import exception.InvalidInputException;
import java.util.Set;

public class Vegetable extends Crop {
    Vegetable(String id, String name, int days, Set<Season> seasons, Set<SoilType> soils,
            boolean irrigation, double yield, double price, double cost) throws InvalidInputException {
        super(id, name, days, seasons, soils, irrigation, yield, price, cost);
    }

    @Override public Category getCategory() { return Category.VEGETABLE; }
    @Override public TaskRules getTaskRules() { return new TaskRules(10, 21, 7); }
}
