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
            db.addUser(new Farmer("juan", "Juan Dela Cruz", User.hash("juan123")));

            db.addPlot(new Plot(db.nextPlotId(), "juan", "North Field", 0.5, SoilType.LOAM, WaterSource.IRRIGATED));
            db.addPlot(new Plot(db.nextPlotId(), "juan", "Back Garden", 0.2, SoilType.SANDY, WaterSource.RAIN_FED));
            db.addPlot(new Plot(db.nextPlotId(), "juan", "East Plot", 0.4, SoilType.CLAY, WaterSource.IRRIGATED));

            EnumSet<Season> dry = EnumSet.of(Season.DRY);
            EnumSet<Season> wet = EnumSet.of(Season.WET);
            EnumSet<Season> both = EnumSet.allOf(Season.class);

            crop(db, "Tomato", 75, dry, EnumSet.of(SoilType.LOAM, SoilType.SANDY), true, 15000, 25, 150000);
            crop(db, "Rice", 120, both, EnumSet.of(SoilType.CLAY, SoilType.LOAM, SoilType.SILT), true, 4500, 20, 55000);
            crop(db, "Corn", 100, both, EnumSet.of(SoilType.LOAM, SoilType.SILT, SoilType.SANDY), false, 5000, 14, 40000);
            crop(db, "Eggplant", 90, both, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 12000, 28, 130000);
            crop(db, "Okra", 60, wet, EnumSet.of(SoilType.LOAM, SoilType.SANDY, SoilType.SILT), false, 7000, 25, 60000);
            crop(db, "Mung Bean", 65, dry, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 1000, 90, 25000);
            crop(db, "Sweet Potato", 110, wet, EnumSet.of(SoilType.SANDY, SoilType.LOAM), false, 10000, 20, 70000);
            crop(db, "Cabbage", 80, dry, EnumSet.of(SoilType.LOAM, SoilType.SILT), true, 20000, 18, 150000);
            crop(db, "Kangkong", 30, both, EnumSet.of(SoilType.CLAY, SoilType.LOAM, SoilType.SILT), true, 12000, 15, 50000);
            crop(db, "Pechay", 30, dry, EnumSet.of(SoilType.LOAM, SoilType.SILT), true, 8000, 25, 60000);
            crop(db, "Peanut", 100, dry, EnumSet.of(SoilType.SANDY, SoilType.LOAM), false, 2000, 70, 50000);
            crop(db, "String Beans", 60, wet, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 6000, 40, 70000);
            crop(db, "Squash", 90, both, EnumSet.of(SoilType.LOAM, SoilType.SANDY), false, 15000, 15, 60000);
        } catch (CroplendarException e) {
            throw new IllegalStateException("Sample data is invalid: " + e.getMessage(), e);
        }
    }

    private static void crop(Database db, String name, int days, EnumSet<Season> seasons, EnumSet<SoilType> soils,
                             boolean irrigation, double yieldPerHa, double price, double cost)
            throws CroplendarException {
        Crop c = new Crop(db.nextCropId(), name, days, seasons, soils, irrigation, yieldPerHa, price, cost);
        db.getCrops().put(c.getId(), c);
    }
}
