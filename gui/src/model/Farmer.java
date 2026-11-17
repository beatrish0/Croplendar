package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A farmer: manages plots, plants crops, follows the task calendar, records harvests. */
public class Farmer extends User {

    public Farmer(String username, String name, String passwordHash) {
        super(username, name, passwordHash);
    }

    @Override
    public String getRole() {
        return "Farmer";
    }

}
