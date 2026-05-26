package com.example.lab5_20222297.model;

import java.util.UUID;

public class Event {

    public static final String PERIODICITY_ONCE   = "once";
    public static final String PERIODICITY_ANNUAL = "annual";

    private String id;
    private String name;
    private int day;
    private int month;   // 1-12
    private int year;
    private int hour;    // -1 si no se especificó
    private int minute;  // -1 si no se especificó
    private String periodicity;
    private int notificationDaysBefore; // 7, 3, 1 ó 0

    public Event() {
        this.id = UUID.randomUUID().toString();
    }

    public Event(String name, int day, int month, int year,
                 int hour, int minute, String periodicity, int notificationDaysBefore) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.day = day;
        this.month = month;
        this.year = year;
        this.hour = hour;
        this.minute = minute;
        this.periodicity = periodicity;
        this.notificationDaysBefore = notificationDaysBefore;
    }

    public boolean hasTime() {
        return hour >= 0 && minute >= 0;
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getHour() { return hour; }
    public void setHour(int hour) { this.hour = hour; }

    public int getMinute() { return minute; }
    public void setMinute(int minute) { this.minute = minute; }

    public String getPeriodicity() { return periodicity; }
    public void setPeriodicity(String periodicity) { this.periodicity = periodicity; }

    public int getNotificationDaysBefore() { return notificationDaysBefore; }
    public void setNotificationDaysBefore(int days) { this.notificationDaysBefore = days; }
}
