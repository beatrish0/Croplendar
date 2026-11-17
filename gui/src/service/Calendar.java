package service;

import exception.*;
import model.*;
import data.*;
import util.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Read-only view of the task schedule (of one farmer, or of everyone when owner is null). */
public class Calendar {
    private final Database db;
    private final String owner;

    public Calendar(Database db, String owner) {
        this.db = db;
        this.owner = owner;
    }

    /** All tasks, sorted by due date. */
    public List<Task> getTasks() {
        List<Task> list = new ArrayList<>();
        for (Task t : db.getTasks()) {
            if (owner == null || owner.equals(t.getOwner())) {
                list.add(t);
            }
        }
        list.sort(Comparator.comparing(Task::getDueDate).thenComparing(Task::getDescription));
        return List.copyOf(list);
    }

    /** Tasks filtered by status. */
    public List<Task> getTasks(TaskStatus status) {
        LocalDate today = db.getToday();
        List<Task> list = new ArrayList<>();
        for (Task t : getTasks()) {
            if (t.getStatus(today) == status) {
                list.add(t);
            }
        }
        return List.copyOf(list);
    }

    /** Tasks of one plot. */
    public List<Task> getTasks(Plot plot) {
        List<Task> list = new ArrayList<>();
        for (Task t : getTasks()) {
            if (t.getPlotId().equals(plot.getId())) {
                list.add(t);
            }
        }
        return List.copyOf(list);
    }

    public List<Task> getOverdueTasks() {
        return getTasks(TaskStatus.OVERDUE);
    }

    public List<Task> getTodayTasks() {
        return getTasks(TaskStatus.DUE_TODAY);
    }

    /** Upcoming tasks due within the next N days. */
    public List<Task> getUpcomingTasks(int days) {
        LocalDate limit = db.getToday().plusDays(days);
        List<Task> list = new ArrayList<>();
        for (Task t : getTasks(TaskStatus.UPCOMING)) {
            if (!t.getDueDate().isAfter(limit)) {
                list.add(t);
            }
        }
        return List.copyOf(list);
    }
}

