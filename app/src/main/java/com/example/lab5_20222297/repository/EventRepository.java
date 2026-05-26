package com.example.lab5_20222297.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.lab5_20222297.model.Event;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EventRepository {

    private static final String PREFS_NAME = "events_prefs";
    private static final String KEY_EVENTS = "events_list";

    private final SharedPreferences prefs;

    public EventRepository(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String json = prefs.getString(KEY_EVENTS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                events.add(fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return events;
    }

    public void saveEvent(Event event) {
        List<Event> events = getAllEvents();
        events.removeIf(e -> e.getId().equals(event.getId()));
        events.add(event);
        persistAll(events);
    }

    public void deleteEvent(String eventId) {
        List<Event> events = getAllEvents();
        events.removeIf(e -> e.getId().equals(eventId));
        persistAll(events);
    }

    public Event getEventById(String id) {
        for (Event e : getAllEvents()) {
            if (e.getId().equals(id)) return e;
        }
        return null;
    }

    private void persistAll(List<Event> events) {
        JSONArray array = new JSONArray();
        for (Event e : events) {
            try {
                array.put(toJson(e));
            } catch (JSONException ex) {
                ex.printStackTrace();
            }
        }
        prefs.edit().putString(KEY_EVENTS, array.toString()).apply();
    }

    private JSONObject toJson(Event e) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", e.getId());
        obj.put("name", e.getName());
        obj.put("day", e.getDay());
        obj.put("month", e.getMonth());
        obj.put("year", e.getYear());
        obj.put("hour", e.getHour());
        obj.put("minute", e.getMinute());
        obj.put("periodicity", e.getPeriodicity());
        obj.put("notificationDaysBefore", e.getNotificationDaysBefore());
        return obj;
    }

    private Event fromJson(JSONObject obj) throws JSONException {
        Event e = new Event();
        e.setId(obj.getString("id"));
        e.setName(obj.getString("name"));
        e.setDay(obj.getInt("day"));
        e.setMonth(obj.getInt("month"));
        e.setYear(obj.getInt("year"));
        e.setHour(obj.getInt("hour"));
        e.setMinute(obj.getInt("minute"));
        e.setPeriodicity(obj.getString("periodicity"));
        e.setNotificationDaysBefore(obj.getInt("notificationDaysBefore"));
        return e;
    }
}
