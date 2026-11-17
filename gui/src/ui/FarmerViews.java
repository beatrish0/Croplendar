package ui;

import exception.InvalidInputException;
import model.*;
import service.*;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

import static ui.MainWindow.*;

final class FarmerViews {
    private final MainWindow window;
    private final CropService service;
    private YearMonth month;
    private Planting filter;
    private boolean gridView;

    FarmerViews(MainWindow window) {
        this.window = window;
        service = window.service;
        moveCalendarToToday();
    }

    void moveCalendarToToday() { month = YearMonth.from(service.today()); }

    JPanel dashboard() {
        LocalDate today = service.today();
        List<Task> pending = service.tasks(window.user).stream().filter(service::activePending).toList();
        List<Planting> active = service.active(window.user);
        List<Plot> free = service.freePlots(window.user);
        JPanel page = box();
        page.add(Theme.section("Hello, " + Theme.displayName(window.user.getName())));
        page.add(Box.createVerticalStrut(Theme.SMALL));
        JPanel cards = new JPanel(new GridLayout(1, 5, Theme.SMALL, 0));
        cards.add(Theme.metric("Overdue", pending.stream().filter(t -> t.getDueDate().isBefore(today)).count(), Theme.BRICK));
        cards.add(Theme.metric("Due Today", pending.stream().filter(t -> t.getDueDate().equals(today)).count(), Theme.AMBER));
        cards.add(Theme.metric("Next 7 Days", pending.stream().filter(t -> t.getDueDate().isAfter(today)
                && !t.getDueDate().isAfter(today.plusDays(7))).count(), Theme.COFFEE));
        cards.add(Theme.metric("Active Crops", active.size(), Theme.COFFEE));
        cards.add(Theme.metric("Free Plots", free.size(), Theme.COFFEE));
        page.add(cards);
        page.add(Box.createVerticalStrut(Theme.SECTION));
        JPanel advisory = Theme.card();
        advisory.add(Theme.caption("Season advisory"), BorderLayout.NORTH);
        advisory.add(Theme.body(CropService.advisory(today)));
        page.add(advisory);

        JPanel growth = box();
        if (active.isEmpty()) growth.add(Theme.body("No active crops. Start one from Crop Recommendation."));
        for (Planting p : active) {
            if (growth.getComponentCount() > 0) growth.add(Box.createVerticalStrut(Theme.SMALL));
            JProgressBar bar = Theme.progress(p.getGrowingDays(), p.getDay(today),
                    "Day " + p.getDay(today) + " of " + p.getGrowingDays());
            JPanel card = Theme.card();
            card.add(Theme.body(p.getCropName() + " on " + p.getPlotName()), BorderLayout.NORTH);
            card.add(bar);
            growth.add(card);
        }
        Theme.addSection(page, "Active crops", growth);
        Theme.addSection(page, "Free plots", Theme.body(free.isEmpty() ? "No free plots."
                : String.join(", ", free.stream().map(Plot::getName).toList())));

        JPanel root = new JPanel(new BorderLayout());
        if (pending.isEmpty()) {
            Theme.addSection(page, "Pending and overdue tasks", Theme.empty("You're all caught up. No pending tasks."));
        } else {
            JTable table = taskTable(pending);
            Theme.addSection(page, "Pending and overdue tasks", Theme.inlineTable(table));
            root.add(Theme.footer(doneButton(table, pending)), BorderLayout.SOUTH);
        }
        root.add(Theme.verticalScroll(page));
        return root;
    }

    private JTable taskTable(List<Task> tasks) {
        return Theme.table(new String[]{"Task", "Crop / Plot", "Due", "Status"}, tasks.stream().map(t -> {
            Planting p = service.planting(t);
            return new Object[]{t.getDescription(), p == null ? t.getPlotId() : plantingName(p),
                    t.getDueDate(), Theme.status(t.getStatus(service.today()))};
        }).toArray(Object[][]::new));
    }

    private JButton doneButton(JTable table, List<Task> tasks) {
        JButton done = Theme.button("Mark selected task done", () -> window.run(() -> {
            service.complete(window.user, tasks.get(row(table)));
            window.refresh();
        }));
        done.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            int index = table.getSelectedRow();
            done.setEnabled(index >= 0 && service.activePending(tasks.get(index)) && tasks.get(index).canMarkManually());
        });
        return done;
    }

    JPanel plots() {
        List<Plot> plots = service.plots(window.user);
        JTable table = Theme.table(new String[]{"Name", "Hectares", "Soil", "Water", "Current crop"},
                plots.stream().map(p -> {
                    Planting active = service.currentCrop(p);
                    return new Object[]{p.getName(), p.getSizeHa(), p.getSoil(), p.getWater(),
                            active == null ? "Free" : active.getCropName()};
                }).toArray(Object[][]::new));
        JPanel panel = new JPanel(new BorderLayout());
        if (plots.isEmpty()) {
            panel.add(Theme.empty("No plots yet. Add your first plot."), BorderLayout.NORTH);
        } else {
            panel.add(Theme.scroll(table));
        }
        panel.add(Theme.footer(Theme.button("Add plot", () -> plotForm(null)),
                Theme.secondary("Edit plot", () -> window.run(() -> plotForm(plots.get(row(table))))),
                Theme.danger("Delete plot", () -> window.run(() -> {
                    Plot plot = plots.get(row(table));
                    if (window.confirmDelete("Delete " + plot.getName() + "?")) {
                        service.removePlot(window.user, plot);
                        window.refresh();
                    }
                })),
                Theme.secondary("Planting history", () -> window.run(() -> history(plots.get(row(table)))))), BorderLayout.SOUTH);
        return panel;
    }

    private void history(Plot plot) {
        JTable table = Theme.table(new String[]{"Crop", "Planting date", "Expected harvest", "Status"},
                service.plantings(window.user).stream().filter(p -> p.getPlotId().equals(plot.getId()))
                        .map(p -> new Object[]{p.getCropName(), p.getStartDate(), p.getHarvestDate(), p.getStatus()})
                        .toArray(Object[][]::new));
        window.show("Planting history - " + plot.getName(), table.getRowCount() == 0
                ? AppDialog.message("No plantings yet.") : dialogTable(table));
    }

    private void plotForm(Plot plot) {
        JTextField name = field(plot == null ? "" : plot.getName());
        JTextField size = field(plot == null ? "" : plot.getSizeHa());
        JComboBox<SoilType> soil = Theme.field(new JComboBox<>(new SoilType[]{SoilType.LOAM, SoilType.CLAY, SoilType.SANDY}));
        JComboBox<WaterSource> water = Theme.field(new JComboBox<>(WaterSource.values()));
        if (plot != null) {
            if (plot.getSoil() == SoilType.SILT) soil.addItem(SoilType.SILT);
            soil.setSelectedItem(plot.getSoil());
            water.setSelectedItem(plot.getWater());
        }
        window.edit(plot == null ? "Add plot" : "Edit plot",
                form("Name", name, "Size (hectares)", size, "Soil", soil, "Water source", water), () -> {
                    service.savePlot(window.user, plot, name.getText(), number(size, "Plot size"),
                            (SoilType) soil.getSelectedItem(), (WaterSource) water.getSelectedItem());
                    window.refresh();
                });
    }

    JPanel recommend() {
        List<Plot> free = service.freePlots(window.user);
        JPanel panel = new JPanel(new BorderLayout(0, Theme.SMALL));
        if (free.isEmpty() || service.crops().isEmpty()) {
            panel.add(Theme.empty(free.isEmpty() ? "No free plots. Add a plot or finish a harvest." : "No crops available."),
                    BorderLayout.NORTH);
            return panel;
        }

        JComboBox<String> plot = new JComboBox<>(free.stream().map(Plot::getName).toArray(String[]::new));
        JComboBox<Month> plantingMonth = new JComboBox<>(Month.values());
        plantingMonth.setSelectedItem(service.today().getMonth());
        List<RecommendationStrategy> strategies = List.of(new BestOverallStrategy(), new SeasonBasedStrategy(),
                new SoilBasedStrategy(), new ProfitBasedStrategy());
        JComboBox<String> strategy = new JComboBox<>(new String[]{"Best overall", "Season fit", "Soil fit", "Profit"});
        JPanel results = new JPanel(new BorderLayout());
        Runnable rank = () -> {
            Plot selected = free.get(plot.getSelectedIndex());
            Month selectedMonth = (Month) plantingMonth.getSelectedItem();
            Recommender recommender = new Recommender(strategies.get(strategy.getSelectedIndex()));
            List<Crop> ranked = recommender.rankCrops(service.crops(), selected, selectedMonth);
            JTable table = Theme.table(new String[]{"Crop", "Match", "Days to harvest", "Estimated profit"},
                    ranked.stream().map(c -> new Object[]{c.getName(), (int) c.computeMatchScore(selected, selectedMonth) + "%",
                            c.getGrowingDays(), money(c.estimatedProfit(selected))}).toArray(Object[][]::new));
            results.removeAll();
            results.add(Theme.scroll(table));
            results.add(Theme.footer(Theme.button("Start planting", () -> window.run(() ->
                    startPlanting(selected, ranked.get(row(table)), selectedMonth)))), BorderLayout.SOUTH);
            results.revalidate();
            results.repaint();
        };
        plot.addActionListener(e -> rank.run());
        plantingMonth.addActionListener(e -> rank.run());
        strategy.addActionListener(e -> rank.run());
        JPanel filters = new JPanel(new GridLayout(1, 3, Theme.MEDIUM, 0));
        filters.add(Theme.filter("Plot", Theme.field(plot)));
        filters.add(Theme.filter("Planting month", Theme.field(plantingMonth)));
        filters.add(Theme.filter("Strategy", Theme.field(strategy)));
        panel.add(filters, BorderLayout.NORTH);
        panel.add(results);
        rank.run();
        return panel;
    }

    private void startPlanting(Plot plot, Crop crop, Month suggestedMonth) {
        LocalDate today = service.today();
        int year = today.getYear() + (suggestedMonth.getValue() < today.getMonthValue() ? 1 : 0);
        LocalDate suggested = today.getMonth() == suggestedMonth ? today : LocalDate.of(year, suggestedMonth, 1);
        JTextField start = field(suggested);
        window.edit("Start planting " + crop.getName(), form("Planting date (YYYY-MM-DD)", start), () -> {
            LocalDate date = date(start);
            if (!crop.getMonths().contains(date.getMonth()) && !window.confirm(crop.getName()
                    + " is outside its best planting months. Start planting anyway?")) return;
            service.startPlanting(window.user, plot, crop, date);
            window.refresh();
            window.info("Planting started. Open Calendar and Tasks to see its schedule.");
        });
    }

    JPanel calendar() {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.SMALL));
        List<Planting> plantings = service.plantings(window.user);
        List<String> options = new ArrayList<>();
        options.add("All plantings");
        plantings.forEach(p -> options.add(plantingName(p) + " (" + p.getStartDate() + ")"));
        JComboBox<String> planting = new JComboBox<>(options.toArray(String[]::new));
        planting.setSelectedIndex(filter == null ? 0 : plantings.indexOf(filter) + 1);
        planting.addActionListener(e -> {
            filter = planting.getSelectedIndex() == 0 ? null : plantings.get(planting.getSelectedIndex() - 1);
            window.refresh();
        });
        JPanel controls = new JPanel(new BorderLayout(Theme.MEDIUM, 0));
        controls.add(Theme.filter("Planting", Theme.field(planting)));
        JPanel toggle = new JPanel(new BorderLayout());
        toggle.add(Theme.secondary(gridView ? "Task list" : "Month grid", () -> {
            gridView = !gridView;
            window.refresh();
        }), BorderLayout.SOUTH);
        controls.add(toggle, BorderLayout.EAST);
        panel.add(controls, BorderLayout.NORTH);
        List<Task> tasks = service.tasks(window.user).stream()
                .filter(t -> filter == null || filter.getId().equals(t.getPlantingId())).toList();
        panel.add(gridView ? monthGrid(tasks) : groupedTasks(tasks));
        return panel;
    }

    private JComponent groupedTasks(List<Task> tasks) {
        JTabbedPane statuses = Theme.tabs();
        for (TaskStatus status : TaskStatus.values()) {
            List<Task> matching = tasks.stream().filter(t -> t.getStatus(service.today()) == status).toList();
            Map<String, List<Task>> groups = new LinkedHashMap<>();
            for (Task task : matching) {
                groups.computeIfAbsent(task.getPlantingId() + "/" + task.getType(), key -> new ArrayList<>()).add(task);
            }
            JPanel content = box();
            if (groups.isEmpty()) content.add(Theme.empty("No tasks in this status."));
            for (List<Task> group : groups.values()) {
                JPanel card = Theme.card();
                Task first = group.getFirst();
                Planting p = service.planting(first);
                String description = first.getDescription();
                if (group.size() > 1 && p != null) {
                    List<Task> series = tasks.stream().filter(t -> t.getPlantingId().equals(first.getPlantingId())
                            && t.getType().equals(first.getType())).toList();
                    long interval = ChronoUnit.DAYS.between(series.get(0).getDueDate(), series.get(1).getDueDate());
                    long from = ChronoUnit.DAYS.between(p.getStartDate(), first.getDueDate());
                    long to = ChronoUnit.DAYS.between(p.getStartDate(), group.getLast().getDueDate());
                    description += " every " + interval + " days (day " + from + "-" + to + ")";
                }
                card.add(Theme.body(description + (p == null ? "" : " - " + plantingName(p))), BorderLayout.NORTH);
                JTable table = taskTable(group);
                card.add(Theme.inlineTable(table));
                card.add(Theme.footer(doneButton(table, group)), BorderLayout.SOUTH);
                if (content.getComponentCount() > 0) content.add(Box.createVerticalStrut(Theme.MEDIUM));
                content.add(card);
            }
            statuses.addTab(Theme.status(status) + " (" + matching.size() + ")", Theme.verticalScroll(content));
        }
        return statuses;
    }

    private JPanel monthGrid(List<Task> tasks) {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.SMALL));
        panel.add(actions(Theme.secondary("Previous", () -> { month = month.minusMonths(1); window.refresh(); }),
                Theme.section(month.getMonth() + " " + month.getYear()),
                Theme.secondary("Next", () -> { month = month.plusMonths(1); window.refresh(); }),
                Theme.secondary("Today", () -> { moveCalendarToToday(); window.refresh(); })), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(7, 7, Theme.XS, Theme.XS));
        for (String day : new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}) {
            grid.add(dayLabel(day));
        }
        Map<LocalDate,List<Task>> dateTasks = new HashMap<>();
        for (Task t : tasks) dateTasks.computeIfAbsent(t.getDueDate(), key -> new ArrayList<>()).add(t);
        TreeSet<LocalDate> marked = new TreeSet<>(dateTasks.keySet());
        LocalDate start = month.atDay(1);
        start = start.minusDays(start.getDayOfWeek().getValue() - 1L);
        for (int i = 0; i < 42; i++) {
            LocalDate date = start.plusDays(i);
            if (!YearMonth.from(date).equals(month)) {
                grid.add(new JLabel());
                continue;
            }
            List<Task> daily = dateTasks.getOrDefault(date, List.of());
            Theme.ButtonStyle style = date.equals(service.today()) ? Theme.ButtonStyle.CURRENT_DAY : Theme.ButtonStyle.DAY;
            JButton button = Theme.button(date.getDayOfMonth() + (marked.contains(date) ? " (" + daily.size() + ")" : ""),
                    style, () -> dayTasks(date, daily));
            button.setEnabled(!daily.isEmpty());
            grid.add(button);
        }
        panel.add(grid);
        return panel;
    }

    private void dayTasks(LocalDate date, List<Task> tasks) {
        JTable table = taskTable(tasks);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(dialogTable(table));
        JButton done = Theme.button("Mark selected task done", () -> window.run(() -> {
            service.complete(window.user, tasks.get(row(table)));
            SwingUtilities.getWindowAncestor(panel).dispose();
            window.refresh();
        }));
        panel.add(Theme.footer(done), BorderLayout.SOUTH);
        window.show(date.toString(), panel);
    }

    JPanel harvest() {
        JPanel panel = new JPanel(new BorderLayout());
        List<Planting> active = service.active(window.user);
        if (active.isEmpty()) {
            panel.add(Theme.empty("No active plantings to harvest."), BorderLayout.NORTH);
            return panel;
        }
        JTable table = Theme.table(new String[]{"Crop", "Plot", "Start date", "Expected harvest", "Estimated profit"},
                active.stream().map(p -> new Object[]{p.getCropName(), p.getPlotName(), p.getStartDate(),
                        p.getHarvestDate(), money(p.getEstimatedProfit())}).toArray(Object[][]::new));
        panel.add(Theme.scroll(table));
        panel.add(Theme.footer(Theme.button("Record selected harvest", () -> window.run(() -> harvestForm(active.get(row(table)))))),
                BorderLayout.SOUTH);
        return panel;
    }

    private void harvestForm(Planting p) {
        JTextField date = field(service.today());
        JTextField weight = field("");
        JTextField price = field(p.getPricePerKg());
        JTextField cost = field(p.getCostEstimate());
        window.edit("Record harvest - " + plantingName(p), form("Harvest date (YYYY-MM-DD)", date, "Actual yield (kg)",
                weight, "Selling price per kg (P)", price, "Production cost (P)", cost), () -> {
                    Harvest h = service.harvest(window.user, p, date(date), number(weight, "Yield"),
                            number(price, "Selling price"), number(cost, "Production cost"));
                    window.refresh();
                    window.info("Harvest saved.\nRevenue: " + money(h.getRevenue()) + "\nProfit: " + money(h.computeProfit())
                            + "\nDifference from estimate: " + money(h.computeProfit() - p.getEstimatedProfit()));
                });
    }

    private static JLabel dayLabel(String day) {
        JLabel label = Theme.caption(day);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private static JScrollPane dialogTable(JTable table) {
        JScrollPane scroll = Theme.scroll(table);
        int height = Math.min(6, table.getRowCount()) * Theme.ROW_HEIGHT + table.getTableHeader().getPreferredSize().height;
        scroll.setPreferredSize(new Dimension(Theme.DIALOG_WIDTH + 7 * Theme.PAGE, height));
        return scroll;
    }

    private static String plantingName(Planting p) { return p.getCropName() + " on " + p.getPlotName(); }
}


