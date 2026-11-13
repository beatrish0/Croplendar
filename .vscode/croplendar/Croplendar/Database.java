import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/** In-memory store of all Croplendar data (collections described in the proposal). */
public class Database {
    private final HashMap<String, User> users = new HashMap<>();          // key: lower-case username
    private final HashMap<String, Crop> crops = new LinkedHashMap<>();    // key: crop id
    private final ArrayList<Plot> plots = new ArrayList<>();
    private final ArrayList<Planting> plantings = new ArrayList<>();
    private final ArrayList<Task> tasks = new ArrayList<>();
    private final ArrayList<Harvest> harvests = new ArrayList<>();
    private final ArrayList<Calamity> calamities = new ArrayList<>();
    private LocalDate today = LocalDate.now();

    private int nextCrop = 1, nextPlot = 1, nextPlanting = 1, nextTask = 1, nextHarvest = 1, nextCalamity = 1;

    public void clear() {
        users.clear();
        crops.clear();
        plots.clear();
        plantings.clear();
        tasks.clear();
        harvests.clear();
        calamities.clear();
        nextCrop = nextPlot = nextPlanting = nextTask = nextHarvest = nextCalamity = 1;
        today = LocalDate.now();
    }

    // ---------- ids ----------
    public String nextCropId() { return String.format("C%02d", nextCrop++); }
    public String nextPlotId() { return "P" + (nextPlot++); }
    public String nextPlantingId() { return "PL" + (nextPlanting++); }
    public String nextTaskId() { return "T" + (nextTask++); }
    public String nextHarvestId() { return "H" + (nextHarvest++); }
    public String nextCalamityId() { return "K" + (nextCalamity++); }

    public int[] getCounters() {
        return new int[]{nextCrop, nextPlot, nextPlanting, nextTask, nextHarvest, nextCalamity};
    }

    public void setCounters(int[] c) {
        nextCrop = c[0];
        nextPlot = c[1];
        nextPlanting = c[2];
        nextTask = c[3];
        nextHarvest = c[4];
        nextCalamity = c[5];
    }

    // ---------- simple access ----------
    public HashMap<String, User> getUsers() { return users; }
    public HashMap<String, Crop> getCrops() { return crops; }
    public ArrayList<Plot> getPlots() { return plots; }
    public ArrayList<Planting> getPlantings() { return plantings; }
    public ArrayList<Task> getTasks() { return tasks; }
    public ArrayList<Harvest> getHarvests() { return harvests; }
    public ArrayList<Calamity> getCalamities() { return calamities; }
    public LocalDate getToday() { return today; }
    public void setToday(LocalDate d) { this.today = d; }

    // ---------- users ----------
    public void addUser(User u) throws DuplicateEntryException {
        String key = u.getUsername().toLowerCase();
        if (users.containsKey(key)) {
            throw new DuplicateEntryException("Username '" + u.getUsername() + "' is already taken.");
        }
        users.put(key, u);
    }

    public User authenticate(String username, String password) throws AuthenticationException {
        User u = users.get(username.toLowerCase());
        if (u == null || !u.checkPassword(password)) {
            throw new AuthenticationException("Wrong username or password.");
        }
        return u;
    }

    public List<Farmer> getFarmers() {
        List<Farmer> list = new ArrayList<>();
        for (User u : users.values()) {
            if (u instanceof Farmer) {
                list.add((Farmer) u);
            }
        }
        list.sort((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername()));
        return list;
    }

    // ---------- crops (admin only) ----------
    private void requireAdmin(User actor) throws AuthenticationException {
        if (!(actor instanceof Admin)) {
            throw new AuthenticationException("Access denied: this function is for admins only.");
        }
    }

    public Crop findCropByName(String name) {
        for (Crop c : crops.values()) {
            if (c.getName().equalsIgnoreCase(name.trim())) {
                return c;
            }
        }
        return null;
    }

    /** Looks a crop up by ID or by name. */
    public Crop getCrop(String idOrName) throws CropNotFoundException {
        Crop c = crops.get(idOrName.trim().toUpperCase());
        if (c == null) {
            c = findCropByName(idOrName);
        }
        if (c == null) {
            throw new CropNotFoundException("No crop found with ID or name '" + idOrName + "'.");
        }
        return c;
    }

    public void addCrop(Crop c, User actor) throws CroplendarException {
        requireAdmin(actor);
        if (findCropByName(c.getName()) != null) {
            throw new DuplicateEntryException("A crop named '" + c.getName() + "' already exists.");
        }
        crops.put(c.getId(), c);
    }

    public void removeCrop(String idOrName, User actor) throws CroplendarException {
        requireAdmin(actor);
        Crop c = getCrop(idOrName);
        for (Planting p : plantings) {
            if (p.isActive() && p.getCropId().equals(c.getId())) {
                throw new InvalidInputException("'" + c.getName() + "' is used by an active planting and cannot be removed.");
            }
        }
        crops.remove(c.getId());
    }

    // ---------- plots ----------
    public void addPlot(Plot p) throws DuplicateEntryException {
        for (Plot other : plots) {
            if (other.getOwner().equals(p.getOwner()) && other.getName().equalsIgnoreCase(p.getName())) {
                throw new DuplicateEntryException("You already have a plot named '" + p.getName() + "'.");
            }
        }
        plots.add(p);
    }

    public Plot getPlot(String id) throws PlotNotFoundException {
        for (Plot p : plots) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        throw new PlotNotFoundException("No plot with ID '" + id + "'.");
    }

    public List<Plot> getPlotsOf(String owner) {
        List<Plot> list = new ArrayList<>();
        for (Plot p : plots) {
            if (p.getOwner().equals(owner)) {
                list.add(p);
            }
        }
        return list;
    }

    // ---------- plantings ----------
    public Planting getPlanting(String id) {
        for (Planting p : plantings) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Planting> getPlantingsOf(String owner) {
        List<Planting> list = new ArrayList<>();
        for (Planting p : plantings) {
            if (owner == null || p.getOwner().equals(owner)) {
                list.add(p);
            }
        }
        return list;
    }

    public List<Planting> getActivePlantingsOf(String owner) {
        List<Planting> list = new ArrayList<>();
        for (Planting p : getPlantingsOf(owner)) {
            if (p.isActive()) {
                list.add(p);
            }
        }
        return list;
    }

    public Planting getActivePlantingOnPlot(String plotId) {
        for (Planting p : plantings) {
            if (p.isActive() && p.getPlotId().equals(plotId)) {
                return p;
            }
        }
        return null;
    }
}
