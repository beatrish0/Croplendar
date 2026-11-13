import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/** Crop data managed by the admin. Fields are private; setters validate. */
public class Crop {
    private final String id;
    private String name;
    private int growingDays;
    private EnumSet<Season> seasons;
    private EnumSet<SoilType> soils;
    private boolean needsIrrigation;
    private double yieldPerHa;   // kg per hectare
    private double pricePerKg;   // pesos
    private double costPerHa;    // pesos

    public Crop(String id, String name, int growingDays, Set<Season> seasons, Set<SoilType> soils,
                boolean needsIrrigation, double yieldPerHa, double pricePerKg, double costPerHa)
            throws InvalidInputException {
        this.id = id;
        setName(name);
        setGrowingDays(growingDays);
        setSeasons(seasons);
        setSoils(soils);
        this.needsIrrigation = needsIrrigation;
        setYieldPerHa(yieldPerHa);
        setPricePerKg(pricePerKg);
        setCostPerHa(costPerHa);
    }

    // ---------- scoring ----------
    /** 40 points if the crop suits the season of the planting month, else 0. */
    public double seasonScore(Month month) {
        return seasons.contains(Season.of(month)) ? 40 : 0;
    }

    /** 40 points if the crop suits the plot's soil, else 0. */
    public double soilScore(Plot plot) {
        return soils.contains(plot.getSoil()) ? 40 : 0;
    }

    /** 20 points if the plot's water supply meets the crop's needs, else 0. */
    public double waterScore(Plot plot) {
        return (!needsIrrigation || plot.getWater() == WaterSource.IRRIGATED) ? 20 : 0;
    }

    /** Match percentage (0-100) of this crop for a plot and planting month. */
    public double computeMatchScore(Plot plot, Month month) {
        return seasonScore(month) + soilScore(plot) + waterScore(plot);
    }

    public double expectedYield(Plot plot) {
        return yieldPerHa * plot.getSizeHa();
    }

    public double estimatedProfit(Plot plot) {
        return (yieldPerHa * pricePerKg - costPerHa) * plot.getSizeHa();
    }

    // ---------- getters ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public int getGrowingDays() { return growingDays; }
    public EnumSet<Season> getSeasons() { return EnumSet.copyOf(seasons); }
    public EnumSet<SoilType> getSoils() { return EnumSet.copyOf(soils); }
    public boolean needsIrrigation() { return needsIrrigation; }
    public double getYieldPerHa() { return yieldPerHa; }
    public double getPricePerKg() { return pricePerKg; }
    public double getCostPerHa() { return costPerHa; }

    // ---------- validating setters ----------
    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Crop name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setGrowingDays(int days) throws InvalidInputException {
        if (days < 1 || days > 400) {
            throw new InvalidInputException("Growing days must be between 1 and 400.");
        }
        this.growingDays = days;
    }

    public void setSeasons(Set<Season> s) throws InvalidInputException {
        if (s == null || s.isEmpty()) {
            throw new InvalidInputException("A crop needs at least one suitable season.");
        }
        this.seasons = EnumSet.copyOf(s);
    }

    public void setSoils(Set<SoilType> s) throws InvalidInputException {
        if (s == null || s.isEmpty()) {
            throw new InvalidInputException("A crop needs at least one suitable soil type.");
        }
        this.soils = EnumSet.copyOf(s);
    }

    public void setNeedsIrrigation(boolean v) {
        this.needsIrrigation = v;
    }

    public void setYieldPerHa(double v) throws InvalidInputException {
        if (v <= 0) {
            throw new InvalidInputException("Expected yield must be more than zero.");
        }
        this.yieldPerHa = v;
    }

    public void setPricePerKg(double v) throws InvalidInputException {
        if (v <= 0) {
            throw new InvalidInputException("Price must be more than zero.");
        }
        this.pricePerKg = v;
    }

    public void setCostPerHa(double v) throws InvalidInputException {
        if (v < 0) {
            throw new InvalidInputException("Cost cannot be negative.");
        }
        this.costPerHa = v;
    }
}
