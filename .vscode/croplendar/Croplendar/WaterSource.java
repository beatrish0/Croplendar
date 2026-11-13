/** Water source of a plot. */
public enum WaterSource {
    IRRIGATED("Irrigated"), RAIN_FED("Rain-fed");

    private final String label;

    WaterSource(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
