package model;

import exception.InvalidInputException;
import java.time.Month;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public final class CropFactory {
    private CropFactory() {}

    public static Crop create(Category category, String id, String name, int days, Set<Month> months,
            Set<SoilType> soils, boolean irrigation, double yield, double price, double cost,
            int wateringInterval) throws InvalidInputException {
        if (category == null || months == null || months.isEmpty()) {
            throw new InvalidInputException("Choose a category and at least one planting month.");
        }
        EnumSet<Season> seasons = EnumSet.noneOf(Season.class);
        for (Month month : months) seasons.add(Season.of(month));

        Crop crop = switch (category) {
            case VEGETABLE -> new Vegetable(id, name, days, seasons, soils, irrigation, yield, price, cost);
            case GRAIN -> new Grain(id, name, days, seasons, soils, irrigation, yield, price, cost);
            case ROOT_CROP -> new RootCrop(id, name, days, seasons, soils, irrigation, yield, price, cost);
            case FRUIT_TREE -> new FruitTree(id, name, days, seasons, soils, irrigation, yield, price, cost);
        };
        crop.setMonths(months);
        crop.setWateringInterval(wateringInterval);
        return crop;
    }

    /** Older files used seasons and had a four-day watering interval. */
    public static Crop legacy(String id, String name, int days, Set<Season> seasons, Set<SoilType> soils,
            boolean irrigation, double yield, double price, double cost) throws InvalidInputException {
        Category category = switch (name.toLowerCase(Locale.ROOT)) {
            case "rice", "corn", "mung bean", "peanut" -> Category.GRAIN;
            case "sweet potato", "cassava", "potato" -> Category.ROOT_CROP;
            case "calamansi", "mango" -> Category.FRUIT_TREE;
            default -> Category.VEGETABLE;
        };
        EnumSet<Month> months = EnumSet.noneOf(Month.class);
        for (Month month : Month.values()) if (seasons.contains(Season.of(month))) months.add(month);
        return create(category, id, name, days, months, soils, irrigation, yield, price, cost, 4);
    }
}
