package model;

import exception.InvalidInputException;
import java.util.Set;

public class RootCrop extends Crop {
    RootCrop(String id, String name, int days, Set<Season> seasons, Set<SoilType> soils,
            boolean irrigation, double yield, double price, double cost) throws InvalidInputException {
        super(id, name, days, seasons, soils, irrigation, yield, price, cost);
    }

    @Override public Category getCategory() { return Category.ROOT_CROP; }
    @Override public TaskRules getTaskRules() { return new TaskRules(21, 35, 14); }
}
