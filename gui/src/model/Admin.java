package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** Manages the crop database, schedules calamities and views every farmer's data. */
public class Admin extends User {

    public Admin(String username, String name, String passwordHash) {
        super(username, name, passwordHash);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

}
