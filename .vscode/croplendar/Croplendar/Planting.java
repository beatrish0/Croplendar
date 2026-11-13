import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Links one Crop to one Plot with a start date and harvest date. */
public class Planting {
    private final String id;
    private final String owner;
    private final String plotId;
    private final String plotName;
    private final String cropId;
    private final String cropName;
    private final LocalDate startDate;
    private final int growingDays;
    private double expectedYieldKg;
    private double lostYieldKg;
    private final double pricePerKg;
    private final double costEstimate;
    private PlantingStatus status;

    public Planting(String id, String owner, String plotId, String plotName, String cropId, String cropName,
                    LocalDate startDate, int growingDays, double expectedYieldKg, double lostYieldKg,
                    double pricePerKg, double costEstimate, PlantingStatus status) {
        this.id = id;
        this.owner = owner;
        this.plotId = plotId;
        this.plotName = plotName;
        this.cropId = cropId;
        this.cropName = cropName;
        this.startDate = startDate;
        this.growingDays = growingDays;
        this.expectedYieldKg = expectedYieldKg;
        this.lostYieldKg = lostYieldKg;
        this.pricePerKg = pricePerKg;
        this.costEstimate = costEstimate;
        this.status = status;
    }

    /**
     * Builds the dated task schedule from planting to harvest and adds it to the database:
     * watering every 4 days, fertilizing from day 14 every 21 days, pest checks every 14 days
     * from day 10, and one harvest task on the harvest date.
     */
    public List<Task> generateSchedule(Database db) {
        List<Task> list = new ArrayList<>();
        for (int d = 3; d < growingDays; d += 4) {
            list.add(new WateringTask(db.nextTaskId(), id, plotId, owner, startDate.plusDays(d)));
        }
        for (int d = 14; d < growingDays - 7; d += 21) {
            list.add(new FertilizingTask(db.nextTaskId(), id, plotId, owner, startDate.plusDays(d)));
        }
        for (int d = 10; d < growingDays; d += 14) {
            list.add(new PestInspectionTask(db.nextTaskId(), id, plotId, owner, startDate.plusDays(d)));
        }
        list.add(new HarvestTask(db.nextTaskId(), id, plotId, owner, getHarvestDate()));
        list.sort((a, b) -> a.getDueDate().compareTo(b.getDueDate()));
        db.getTasks().addAll(list);
        return list;
    }

    /** Current growth day, clamped between 0 and the growing period. */
    public int getDay(LocalDate today) {
        long d = ChronoUnit.DAYS.between(startDate, today);
        return (int) Math.max(0, Math.min(growingDays, d));
    }

    public void loseYield(double kg) {
        double lost = Math.min(kg, expectedYieldKg);
        expectedYieldKg -= lost;
        lostYieldKg += lost;
    }

    public double getInitialYieldKg() { return expectedYieldKg + lostYieldKg; }
    public double getEstimatedProfit() { return getInitialYieldKg() * pricePerKg - costEstimate; }

    public void markHarvested() { this.status = PlantingStatus.HARVESTED; }
    public boolean isActive() { return status == PlantingStatus.ACTIVE; }

    public LocalDate getHarvestDate() { return startDate.plusDays(growingDays); }
    public String getId() { return id; }
    public String getOwner() { return owner; }
    public String getPlotId() { return plotId; }
    public String getPlotName() { return plotName; }
    public String getCropId() { return cropId; }
    public String getCropName() { return cropName; }
    public LocalDate getStartDate() { return startDate; }
    public int getGrowingDays() { return growingDays; }
    public double getExpectedYieldKg() { return expectedYieldKg; }
    public double getLostYieldKg() { return lostYieldKg; }
    public double getPricePerKg() { return pricePerKg; }
    public double getCostEstimate() { return costEstimate; }
    public PlantingStatus getStatus() { return status; }
}
