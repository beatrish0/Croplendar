package model;

import exception.*;
import data.*;
import service.*;
import util.*;

/** Soil types a plot can have. */
public enum SoilType {
    LOAM("Loam"), SANDY("Sandy"), CLAY("Clay"), SILT("Silt");

    private final String label;

    SoilType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
