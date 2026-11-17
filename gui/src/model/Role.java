package model;

public enum Role {
    FARMER("Farmer"), ADMIN("Administrator");

    private final String label;
    Role(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
