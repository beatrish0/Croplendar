package model;

import exception.*;
import data.*;
import service.*;
import util.*;

/** Status of a scheduled task relative to the simulated date. */
public enum TaskStatus {
    OVERDUE, DUE_TODAY, UPCOMING, COMPLETED
}
