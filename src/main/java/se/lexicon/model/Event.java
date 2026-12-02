package se.lexicon.model;

import  java.time.LocalDateTime;

public class Event {


    //--- fields ---

    private int id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private int capacity;


    //--- constructor ---

    public Event(String title, String description, LocalDateTime startTime, LocalDateTime endTime, String location, int capacity){
        setTitle(title);
        setDescription(description);
        this.startTime = startTime;
        this.endTime = endTime;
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

    public  LocalDateTime getEndTime() {
        return endTime;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    //--- setters ---

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    //--- methods ---

    public String describe(){
        return title + " at " + location + ", " + startTime + " to " + endTime + " (" + capacity + " places)";
    }
}
