package data;

import exception.*;
import model.*;
import service.*;
import util.*;

import java.time.LocalDate;
import java.util.EnumSet;

/** First-run data: an admin, a demo farmer with three plots, and a starter crop database. */
public final class SampleData {
    private SampleData() {
    }

    public static void populate(Database db) {
        try {
            db.setToday(LocalDate.now());
            db.addUser(new Admin("admin", "Administrator", User.hash("admin123")));
            db.addUser(new Farmer("farmer", "Juan Dela Cruz", User.hash("farmer123")));

            db.addPlot(new Plot(db.nextPlotId(), "farmer", "North Field", 0.5, SoilType.LOAM, WaterSource.IRRIGATED));
            db.addPlot(new Plot(db.nextPlotId(), "farmer", "Back Garden", 0.2, SoilType.SANDY, WaterSource.RAIN_FED));
            db.addPlot(new Plot(db.nextPlotId(), "farmer", "East Plot", 0.4, SoilType.CLAY, WaterSource.IRRIGATED));

            EnumSet<Season> dry = EnumSet.of(Season.DRY);
            EnumSet<Season> wet = EnumSet.of(Season.WET);
            EnumSet<Season> both = EnumSet.allOf(Season.class);

            // Yield, price and cost are placeholders to replace with local DA figures.
            crop(db, "Tomato", 75, dry, EnumSet.of(SoilType.LOAM, SoilType.SANDY), true, 15000, 25, 150000);
            crop(db, "Rice", 120, both, EnumSet.of(SoilType.CLAY, SoilType.LOAM, SoilType.SILT), true, 4500, 20, 55000);
            crop(db, "Corn", 100, both, EnumSet.of(SoilType.LOAM, SoilType.SILT, SoilType.SANDY), false, 5000, 14, 40000);
            crop(db, "Eggplant", 90, both, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 12000, 28, 130000);
            crop(db, "Okra", 60, wet, EnumSet.of(SoilType.LOAM, SoilType.SANDY, SoilType.SILT), false, 7000, 25, 60000);
            crop(db, "Mung Bean", 65, dry, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 1000, 90, 25000);
            crop(db, "Sweet Potato", 110, wet, EnumSet.of(SoilType.SANDY, SoilType.LOAM), false, 10000, 20, 70000);
            crop(db, "Cabbage", 60, dry, EnumSet.of(SoilType.LOAM, SoilType.SILT), true, 20000, 18, 150000);
            crop(db, "Kangkong", 30, both, EnumSet.of(SoilType.CLAY, SoilType.LOAM, SoilType.SILT), true, 12000, 15, 50000);
            crop(db, "Pechay", 30, dry, EnumSet.of(SoilType.LOAM, SoilType.SILT), true, 8000, 25, 60000);
            crop(db, "Peanut", 100, dry, EnumSet.of(SoilType.SANDY, SoilType.LOAM), false, 2000, 70, 50000);
            crop(db, "String Beans", 60, wet, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 6000, 40, 70000);
            crop(db, "Squash", 100, both, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 15000, 15, 60000);
            addCalamansi(db);
        } catch (CroplendarException e) {
            throw new IllegalStateException("Sample data is invalid: " + e.getMessage(), e);
        }
    }

    public static void addCalamansi(Database db) throws CroplendarException {
        db.storeCrop(CropFactory.create(Category.FRUIT_TREE, db.nextCropId(), "Calamansi", 1460,
                EnumSet.range(java.time.Month.JUNE, java.time.Month.NOVEMBER),
                EnumSet.of(SoilType.LOAM, SoilType.SANDY), true, 5000, 50, 80000, 2));
    }

    private static void crop(Database db, String name, int days, EnumSet<Season> seasons, EnumSet<SoilType> soils,
                             boolean irrigation, double yieldPerHa, double price, double cost)
            throws CroplendarException {
        Crop c = CropFactory.legacy(db.nextCropId(), name, days, seasons, soils, irrigation, yieldPerHa, price, cost);
        java.time.Month[] months = java.time.Month.values();
        switch (name) {
            case "Tomato" -> c.setMonths(EnumSet.of(months[0], months[1], months[2], months[3], months[4], months[8], months[9]));
            case "Cabbage" -> c.setMonths(EnumSet.range(months[9], months[11]));
            case "Squash" -> c.setMonths(EnumSet.of(months[10], months[11], months[0]));
            case "Pechay" -> c.setMonths(EnumSet.range(months[0], months[2]));
            case "Rice" -> c.setMonths(EnumSet.of(months[5], months[6], months[10], months[11], months[0]));
            case "Corn" -> c.setMonths(EnumSet.of(months[2], months[3], months[4], months[7], months[8]));
            case "Okra", "Eggplant", "String Beans", "Sweet Potato" -> c.setMonths(EnumSet.allOf(java.time.Month.class));
        }
        db.storeCrop(c);
    }
}
