package service;

import data.*;
import exception.*;
import model.*;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/** Shared rules for the Swing screens. Each successful edit is saved here. */
public final class CropService {
    private final Database db = new Database();
    private final DataManager files;

    public CropService(String folder) throws AppException {
        files = new DataManager(db, folder);
        files.load();
        if (!db.getUsers().containsKey("admin")) {
            db.addUser(new Admin("admin", "Administrator", User.hash("admin123")));
        }
        if (!db.getUsers().containsKey("farmer")) {
            db.addUser(new Farmer("farmer", "Demo Farmer", User.hash("farmer123")));
            db.addPlot(new Plot(db.nextPlotId(), "farmer", "North Field", .5, SoilType.LOAM, WaterSource.IRRIGATED));
            db.addPlot(new Plot(db.nextPlotId(), "farmer", "Back Garden", .2, SoilType.SANDY, WaterSource.RAIN_FED));
            db.addPlot(new Plot(db.nextPlotId(), "farmer", "East Plot", .4, SoilType.CLAY, WaterSource.IRRIGATED));
        }
        if (db.getCrops().values().stream().noneMatch(c -> c.getCategory() == Category.FRUIT_TREE)) {
            // Fresh sample data already includes a tree. Existing catalogs are kept as edited.
            if (db.getUsers().containsKey("juan") && db.getCounters()[0] <= 14) SampleData.addCalamansi(db);
        }
        if (db.getToday().isBefore(LocalDate.now())) db.setToday(LocalDate.now());
        save();
    }

    public void save() throws DataFileException { files.save(); }
    public LocalDate today() { return db.getToday(); }
    public List<Crop> crops() { return List.copyOf(db.getCrops().values()); }
    public List<Plot> plots(User user) { return db.getPlotsOf(user.getUsername()); }
    public List<Planting> plantings(User user) { return db.getPlantingsOf(owner(user)); }
    public List<Planting> active(User user) { return db.getActivePlantingsOf(owner(user)); }
    public List<Farmer> farmers() { return db.getFarmers(); }
    public List<Plot> allPlots() { return db.getPlots(); }

    private String owner(User user) { return user.role() == Role.ADMIN ? null : user.getUsername(); }

    public List<Plot> freePlots(User user) {
        return plots(user).stream().filter(p -> p.isAvailable(today())).toList();
    }

    public Planting currentCrop(Plot plot) { return db.getActivePlantingOnPlot(plot.getId()); }
    public Planting planting(Task task) { return db.getPlanting(task.getPlantingId()); }

    public User login(String username, String password, Role role) throws AppException {
        User user = db.authenticate(username.trim(), password);
        if (user.role() != role) throw new AuthException("Choose the role assigned to this account.");
        return user;
    }

    public void register(String username, String name, String password) throws AppException {
        username = username.trim();
        if (!username.matches("[A-Za-z0-9_]+")) {
            throw new InvalidInputException("Use letters, numbers and underscores for the username.");
        }
        if (password.length() < 4) throw new InvalidInputException("Use at least 4 password characters.");
        db.addUser(new Farmer(username, label(name, "Name"), User.hash(password)));
        save();
    }

    public static String label(String value, String field) throws InvalidInputException {
        String text = value.trim();
        if (text.isEmpty() || text.contains("|") || text.chars().anyMatch(Character::isISOControl)) {
            throw new InvalidInputException(field + " is required and cannot contain a pipe or control character.");
        }
        return text;
    }

    public void savePlot(User actor, Plot original, String name, double size, SoilType soil, WaterSource water)
            throws AppException {
        name = label(name, "Plot name");
        for (Plot plot : plots(actor)) {
            if (plot != original && plot.getName().equalsIgnoreCase(name)) {
                throw new InvalidPlotException("You already have a plot with that name.");
            }
        }
        if (original == null) {
            db.addPlot(new Plot(db.nextPlotId(), actor.getUsername(), name, size, soil, water));
        } else {
            requireOwnedPlot(actor, original);
            // Validate the complete edit before changing the original.
            Plot checked = new Plot(original.getId(), actor.getUsername(), name, size, soil, water);
            original.setName(checked.getName());
            original.setSizeHa(checked.getSizeHa());
            original.setSoil(checked.getSoil());
            original.setWater(checked.getWater());
        }
        save();
    }

    public void removePlot(User actor, Plot plot) throws AppException {
        requireOwnedPlot(actor, plot);
        if (currentCrop(plot) != null) throw new InvalidPlotException("Finish the active planting first.");
        db.deletePlot(plot);
        save();
    }

    private void requireOwnedPlot(User actor, Plot plot) throws InvalidPlotException {
        if (!plots(actor).contains(plot)) throw new InvalidPlotException("Choose one of your plots.");
    }

    public void saveCrop(User actor, Crop original, Category category, String name, int days, Set<Month> months,
            Set<SoilType> soils, boolean irrigated, double yield, double price, double cost, int water)
            throws AppException {
        requireAdmin(actor);
        name = label(name, "Crop name");
        Crop sameName = db.findCropByName(name);
        if (sameName != null && sameName != original) throw new InvalidCropException("That crop name is already used.");
        String id = original == null ? db.nextCropId() : original.getId();
        db.storeCrop(CropFactory.create(category, id, name, days, months, soils, irrigated, yield, price, cost, water));
        save();
    }

    public void removeCrop(User actor, Crop crop) throws AppException {
        db.removeCrop(crop.getId(), actor);
        save();
    }

    private void requireAdmin(User user) throws AuthException {
        if (user.role() != Role.ADMIN) throw new AuthException("Administrator access is required.");
    }

    public void startPlanting(User actor, Plot plot, Crop crop, LocalDate date) throws AppException {
        requireOwnedPlot(actor, plot);
        if (!plot.isAvailable(today()) || currentCrop(plot) != null) {
            throw new InvalidPlotException("This plot already has an active planting.");
        }
        if (date.getYear() < 1900 || date.getYear() > 9990) {
            throw new InvalidInputException("Choose a planting year from 1900 to 9990.");
        }
        if (!crops().contains(crop)) throw new InvalidCropException("Choose an available crop.");
        PlantingRecord record = new PlantingRecord(db.nextPlantingId(), actor.getUsername(), plot.getId(),
                plot.getName(), crop.getId(), crop.getName(), date, crop.getGrowingDays(),
                crop.expectedYield(plot), 0, crop.getPricePerKg(), crop.getCostPerHa() * plot.getSizeHa(),
                PlantingStatus.ACTIVE);
        plot.startPlanting(record.getId());
        db.storePlanting(record);
        record.generateSchedule(db, crop);
        save();
    }

    public List<Task> tasks(User user) {
        return db.getTasks().stream().filter(t -> t.getOwner().equals(user.getUsername()))
                .sorted(Comparator.comparing(Task::getDueDate)).toList();
    }

    public void complete(User actor, Task task) throws AppException {
        if (!tasks(actor).contains(task) || planting(task) == null || !planting(task).isActive()) {
            throw new InvalidInputException("Choose a task for one of your active plantings.");
        }
        if (!task.canMarkManually()) throw new InvalidInputException("Use Record Harvest to finish this task.");
        task.markDone();
        save();
    }

    public HarvestRecord harvest(User actor, Planting p, LocalDate date, double yield, double price, double cost)
            throws AppException {
        if (!active(actor).contains(p) || actor.role() != Role.FARMER) {
            throw new InvalidPlotException("Choose one of your active plantings.");
        }
        if (date.isBefore(p.getStartDate()) || date.isAfter(today())) {
            throw new InvalidInputException("Harvest date must be between planting day and today.");
        }
        positive(yield, "Yield");
        positive(price, "Selling price");
        positive(cost, "Production cost");
        Plot plot = db.getPlot(p.getPlotId());
        HarvestRecord harvest = new HarvestRecord(db.nextHarvestId(), p.getId(), p.getOwner(), p.getCropId(),
                p.getCropName(), p.getPlotId(), p.getPlotName(), date, yield, price, cost, 0);
        db.storeHarvest(harvest);
        p.markHarvested();
        plot.finishHarvest();
        for (Task t : tasks(actor)) {
            if (t.getPlantingId().equals(p.getId()) && t.getType().equals("HARVEST")) t.markDone();
        }
        save();
        return harvest;
    }

    public static double positive(double value, String field) throws InvalidInputException {
        if (!Double.isFinite(value) || value <= 0 || value > 1e12) {
            throw new InvalidInputException(field + " must be positive and at most 1 trillion.");
        }
        return value;
    }

    /** Return the simulated clock to the computer's date. Keep all farm records. */
    public void resetTime() throws DataFileException {
        LocalDate previous = today();
        LocalDate actual = LocalDate.now();
        if (previous.equals(actual)) return;

        db.setToday(actual);
        try {
            save();
        } catch (DataFileException error) {
            db.setToday(previous);
            throw error;
        }
    }

    public String advance(User actor, int days) throws AppException {
        LocalDate before = today();
        new TimeSimulator(db).advanceDays(days);
        List<Task> pending = tasks(actor).stream().filter(this::activePending).toList();
        long due = pending.stream().filter(t -> !t.getDueDate().isBefore(before)
                && t.getDueDate().equals(today())).count();
        long overdue = pending.stream().filter(t -> !t.getDueDate().isBefore(before)
                && t.getDueDate().isBefore(today())).count();
        String ready = active(actor).stream().filter(p -> !p.getHarvestDate().isAfter(today()))
                .map(p -> p.getCropName() + " on " + p.getPlotName()).collect(Collectors.joining(", "));
        save();
        return "New date: " + today() + "\nNewly due today: " + due + "\nNewly overdue: " + overdue
                + "\nReady to harvest: " + (ready.isEmpty() ? "None" : ready);
    }

    public boolean activePending(Task task) {
        Planting p = planting(task);
        return !task.isDone() && p != null && p.isActive();
    }

    public static int season(Month month) {
        int m = month.getValue();
        if (m >= 6 && m <= 11) return 2;
        return m >= 3 && m <= 5 ? 1 : 0;
    }

    public static String advisory(LocalDate date) {
        return switch (season(date.getMonth())) {
            case 2 -> "June-November: typhoon and heavy-rain season. Check drainage and local forecasts.";
            case 1 -> "March-May: dry season. Plan irrigation and check soil moisture.";
            default -> "December-February: cool, drier months. Check water availability.";
        };
    }

    public List<Harvest> harvests(User actor, int period, String farmer) {
        LocalDate date = today();
        LocalDate from = switch (period) {
            case 0 -> date.withDayOfMonth(1);
            case 1 -> switch (season(date.getMonth())) {
                case 2 -> LocalDate.of(date.getYear(), 6, 1);
                case 1 -> LocalDate.of(date.getYear(), 3, 1);
                default -> LocalDate.of(date.getMonthValue() == 12 ? date.getYear() : date.getYear() - 1, 12, 1);
            };
            default -> LocalDate.MIN;
        };
        String owner = actor.role() == Role.ADMIN ? farmer : actor.getUsername();
        return db.getHarvests().stream().filter(h -> owner == null || owner.equals(h.getOwner()))
                .filter(h -> !h.getDate().isBefore(from) && (period == 2 || !h.getDate().isAfter(date)))
                .sorted(Comparator.comparing(Harvest::getDate).reversed()).toList();
    }
}


