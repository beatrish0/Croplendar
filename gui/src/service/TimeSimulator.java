package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.LocalDate;



/** Moves the simulated date forward. */
public class TimeSimulator {
    private final Database db;

    public TimeSimulator(Database db) {
        this.db = db;
    }

    /** Advances n days. */
    public void advanceDays(int n) throws InvalidInputException {
        if (n < 1 || n > 365) {
            throw new InvalidInputException("You can advance from 1 to 365 days at a time.");
        }
        db.setToday(db.getToday().plusDays(n));

    }
}

