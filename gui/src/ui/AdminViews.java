package ui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.time.Month;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static ui.MainWindow.*;

final class AdminViews {
    private final MainWindow window;

    AdminViews(MainWindow window) { this.window = window; }

    JPanel home() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel cards = new JPanel(new GridLayout(2, 3, Theme.MEDIUM, Theme.MEDIUM));
        cards.add(metric("Farmer accounts", window.service.farmers().size()));
        cards.add(metric("Plots", window.service.allPlots().size()));
        cards.add(metric("Crop catalog", window.service.crops().size()));
        cards.add(metric("Active plantings", window.service.active(window.user).size()));
        List<Harvest> h = window.service.harvests(window.user, 2, null);
        cards.add(metric("Harvests recorded", h.size()));
        cards.add(metric("Net profit", money(h.stream().mapToDouble(Harvest::computeProfit).sum())));
        panel.add(cards, BorderLayout.NORTH);
        return panel;
    }

    JPanel crops() {
        List<Crop> crops = window.service.crops();
        JTable table = Theme.table(new String[]{"Crop", "Category", "Days", "Water need", "Water interval"},
                crops.stream().map(c -> new Object[]{c.getName(), c.getCategory(), c.getGrowingDays(),
                        c.needsIrrigation() ? "Needs irrigation" : "Rain-fed suitable",
                        c.getWateringInterval() + " days"}).toArray(Object[][]::new));
        JPanel panel = new JPanel(new BorderLayout());
        if (crops.isEmpty()) {
            panel.add(Theme.empty("No crops in the catalog. Add a crop."), BorderLayout.NORTH);
        } else {
            panel.add(Theme.scroll(table));
        }
        panel.add(Theme.footer(Theme.button("Add crop", () -> cropForm(null)),
                Theme.secondary("Edit crop", () -> window.run(() -> cropForm(crops.get(row(table))))),
                Theme.danger("Remove crop", () -> window.run(() -> {
                    Crop c = crops.get(row(table));
                    if (window.confirmDelete("Remove " + c.getName() + " from the crop catalog?")) {
                        window.service.removeCrop(window.user, c);
                        window.refresh();
                    }
                }))), BorderLayout.SOUTH);
        return panel;
    }

    private void cropForm(Crop crop) {
        JTextField name = field(crop == null ? "" : crop.getName());
        JComboBox<Category> category = Theme.field(new JComboBox<>(Category.values()));
        JComboBox<String> water = Theme.field(new JComboBox<>(new String[]{"Rain-fed suitable", "Needs irrigation"}));
        JTextField days = field(crop == null ? "" : crop.getGrowingDays());
        JTextField yield = field(crop == null ? "" : crop.getYieldPerHa());
        JTextField price = field(crop == null ? "" : crop.getPricePerKg());
        JTextField cost = field(crop == null ? "" : crop.getCostPerHa());
        JTextField interval = field(crop == null ? "4" : crop.getWateringInterval());
        JPanel monthsPanel = new JPanel(new GridLayout(2, 6, Theme.XS, Theme.XS));
        Map<Month, JCheckBox> monthBoxes = new java.util.EnumMap<>(Month.class);
        for (Month month : Month.values()) {
            JCheckBox box = Theme.checkBox(month.name().substring(0, 3), crop != null && crop.getMonths().contains(month));
            monthBoxes.put(month, box);
            monthsPanel.add(box);
        }
        JPanel soilsPanel = new JPanel(new GridLayout(1, 0));
        Map<SoilType, JCheckBox> soilBoxes = new java.util.EnumMap<>(SoilType.class);
        for (SoilType soil : SoilType.values()) {
            if (soil == SoilType.SILT && (crop == null || !crop.getSoils().contains(soil))) continue;
            JCheckBox box = Theme.checkBox(soil.toString(), crop != null && crop.getSoils().contains(soil));
            soilBoxes.put(soil, box);
            soilsPanel.add(box);
        }
        if (crop != null) {
            category.setSelectedItem(crop.getCategory());
            water.setSelectedIndex(crop.needsIrrigation() ? 1 : 0);
        }
        for (JTextField numericField : List.of(days, yield, price, cost, interval)) numericField.setColumns(8);
        JPanel schedule = new JPanel(new GridLayout(1, 2, Theme.SMALL, 0));
        schedule.add(Theme.filter("Days to harvest", days));
        schedule.add(Theme.filter("Watering interval (days)", interval));
        JPanel estimates = new JPanel(new GridLayout(1, 3, Theme.SMALL, 0));
        estimates.add(Theme.filter("Yield per ha (kg)", yield));
        estimates.add(Theme.filter("Cost per ha (P)", cost));
        estimates.add(Theme.filter("Price per kg (P)", price));
        window.edit(crop == null ? "Add crop" : "Edit crop", form("Name", name, "Category", category,
                "Best planting months", monthsPanel, "Suitable soils", soilsPanel, "Water need", water,
                "Schedule", schedule, "Estimates", estimates), () -> {
                    EnumSet<Month> months = EnumSet.noneOf(Month.class);
                    monthBoxes.forEach((month, box) -> { if (box.isSelected()) months.add(month); });
                    EnumSet<SoilType> soils = EnumSet.noneOf(SoilType.class);
                    soilBoxes.forEach((soil, box) -> { if (box.isSelected()) soils.add(soil); });
                    window.service.saveCrop(window.user, crop, (Category) category.getSelectedItem(),
                            name.getText(), integer(days, "Days to harvest"), months, soils,
                            water.getSelectedIndex() == 1, number(yield, "Yield"), number(price, "Price"),
                            number(cost, "Cost"), integer(interval, "Watering interval"));
                    window.refresh();
                });
    }

    JPanel reports() {
        JPanel page = new JPanel(new BorderLayout(0, Theme.MEDIUM));
        JComboBox<String> period = new JComboBox<>(new String[]{"This month", "This season", "All time"});
        List<Farmer> farmers = window.user.role() == Role.ADMIN ? window.service.farmers() : List.of();
        JComboBox<String> owner = new JComboBox<>();
        owner.addItem("All farmers");
        for (Farmer farmer : farmers) owner.addItem(Theme.displayName(farmer.getName()) + " (" + farmer.getUsername() + ")");
        JPanel controls = new JPanel(new GridLayout(1, 2, Theme.MEDIUM, 0));
        controls.add(Theme.filter("Period", Theme.field(period)));
        if (window.user.role() == Role.ADMIN) {
            controls.add(Theme.filter("Farmer", Theme.field(owner)));
        } else {
            controls.add(new JPanel());
        }
        page.add(controls, BorderLayout.NORTH);
        JPanel result = new JPanel(new BorderLayout(0, Theme.MEDIUM));
        page.add(result);
        Runnable show = () -> {
            String username = owner.getSelectedIndex() == 0 ? null : farmers.get(owner.getSelectedIndex() - 1).getUsername();
            List<Harvest> harvests = window.service.harvests(window.user, period.getSelectedIndex(), username);
            result.removeAll();
            JPanel cards = new JPanel(new GridLayout(1, 4, Theme.SMALL, 0));
            cards.add(metric("Revenue", money(harvests.stream().mapToDouble(Harvest::getRevenue).sum())));
            cards.add(metric("Production cost", money(harvests.stream().mapToDouble(Harvest::getCost).sum())));
            cards.add(metric("Net profit", money(harvests.stream().mapToDouble(Harvest::computeProfit).sum())));
            cards.add(metric("Yield (kg)", String.format("%.2f", harvests.stream().mapToDouble(Harvest::getYieldKg).sum())));
            result.add(cards, BorderLayout.NORTH);

            JTable table = Theme.table(new String[]{"Date", "Farmer", "Crop", "Plot", "Yield (kg)", "Revenue", "Cost", "Profit"},
                    harvests.stream().map(h -> new Object[]{h.getDate(), h.getOwner(), h.getCropName(), h.getPlotName(),
                            h.getYieldKg(), money(h.getRevenue()), money(h.getCost()), money(h.computeProfit())})
                            .toArray(Object[][]::new));
            Map<String, Double> cropProfit = new TreeMap<>();
            Map<String, Double> plotYield = new TreeMap<>();
            for (Harvest h : harvests) {
                cropProfit.merge(h.getCropName(), h.computeProfit(), Double::sum);
                plotYield.merge(h.getPlotName() + " [" + h.getPlotId() + "]", h.getYieldKg(), Double::sum);
            }
            JTable byPlot = Theme.table(new String[]{"Plot", "Total yield (kg)"}, plotYield.entrySet().stream()
                    .map(e -> new Object[]{e.getKey(), String.format("%.2f", e.getValue())}).toArray(Object[][]::new));
            JTabbedPane tabs = Theme.tabs();
            tabs.addTab("Harvests", harvests.isEmpty() ? emptyReport("No harvests in this period.") : Theme.scroll(table));
            tabs.addTab("Profit per crop", cropProfit.isEmpty() ? emptyReport("No harvests to chart.")
                    : Theme.scroll(new ProfitChart(cropProfit)));
            tabs.addTab("Yield per plot", plotYield.isEmpty() ? emptyReport("No plot yields in this period.")
                    : Theme.scroll(byPlot));
            result.add(tabs);
            result.revalidate();
            result.repaint();
        };
        period.addActionListener(e -> show.run());
        owner.addActionListener(e -> show.run());
        show.run();
        return page;
    }
    private static JPanel metric(String label, Object value) {
        return Theme.metric(label, value, Theme.COFFEE);
    }

    private static JPanel emptyReport(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(Theme.empty(text), BorderLayout.NORTH);
        return panel;
    }
}

