package se.lexicon.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Event {

    //--- constants ---

    // How the app shows and reads dates, e.g. 2026-12-10 18:00.
    public static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    //--- fields ---

    private int id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private int capacity;


    //--- constructor ---

    public Event(String title, String description, LocalDateTime startTime,
                 LocalDateTime endTime, String location, int capacity) {
        setTitle(title);
        setDescription(description);
        setTimes(startTime, endTime);
        setLocation(location);
        setCapacity(capacity);
    }


    //--- getters ---

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    //--- setters ---

    // The id comes from MySQL, so EventDao sets it.
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title can not be blank");
        }
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setCapacity(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Event needs at least 1 space");
        }
        this.capacity = capacity;
    }

    public void setTimes(LocalDateTime startTime, LocalDateTime endTime) {
        if (endTime.isEqual(startTime)) {
            throw new IllegalArgumentException("Start and End time cannot be the same");
        } else if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("End time cannot be before start time");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }
    //--- methods ---

    public String describe() {
        return title + " at " + location + ", " + startTime.format(DATE_TIME_FORMAT) + " to " + endTime.format(DATE_TIME_FORMAT) + " ("
                + capacity + " places)";
    }
}
