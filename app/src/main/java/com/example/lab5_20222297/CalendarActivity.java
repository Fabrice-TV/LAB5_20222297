package com.example.lab5_20222297;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab5_20222297.adapter.CalendarDayAdapter;
import com.example.lab5_20222297.adapter.EventAdapter;
import com.example.lab5_20222297.databinding.ActivityCalendarBinding;
import com.example.lab5_20222297.model.Event;
import com.example.lab5_20222297.notification.NotificationHelper;
import com.example.lab5_20222297.repository.EventRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private ActivityCalendarBinding binding;
    private EventRepository repository;
    private CalendarDayAdapter calendarAdapter;
    private EventAdapter eventAdapter;
    private Calendar currentCal;
    private List<Event> allEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCalendarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Calendario");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        repository  = new EventRepository(this);
        currentCal  = Calendar.getInstance();
        allEvents   = repository.getAllEvents();

        setupCalendarGrid();
        setupEventsList();

        binding.btnPrevMonth.setOnClickListener(v -> {
            currentCal.add(Calendar.MONTH, -1);
            renderCalendar();
        });
        binding.btnNextMonth.setOnClickListener(v -> {
            currentCal.add(Calendar.MONTH, 1);
            renderCalendar();
        });

        renderCalendar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        allEvents = repository.getAllEvents();
        renderCalendar();
    }

    private void setupCalendarGrid() {
        binding.recyclerViewCalendar.setLayoutManager(new GridLayoutManager(this, 7));
        calendarAdapter = new CalendarDayAdapter(new int[0], 0, 0, allEvents,
                this::showEventsFromDay);
        binding.recyclerViewCalendar.setAdapter(calendarAdapter);
    }

    private void setupEventsList() {
        binding.recyclerViewSelectedEvents.setLayoutManager(new LinearLayoutManager(this));
        eventAdapter = new EventAdapter(new ArrayList<>(), new EventAdapter.OnEventClickListener() {
            @Override
            public void onEditClick(Event event) {
                Intent intent = new Intent(CalendarActivity.this, AddEditEventActivity.class);
                intent.putExtra("event_id", event.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Event event) {
                NotificationHelper.cancelNotification(CalendarActivity.this, event);
                repository.deleteEvent(event.getId());
                allEvents = repository.getAllEvents();
                renderCalendar();
                binding.recyclerViewSelectedEvents.setVisibility(View.GONE);
                binding.tvSelectedDate.setVisibility(View.GONE);
                binding.tvNoEvents.setVisibility(View.GONE);
            }
        });
        binding.recyclerViewSelectedEvents.setAdapter(eventAdapter);
    }

    private void renderCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", new Locale("es", "PE"));
        String monthTitle = sdf.format(currentCal.getTime());
        binding.tvMonthYear.setText(
                monthTitle.substring(0, 1).toUpperCase() + monthTitle.substring(1));

        int month = currentCal.get(Calendar.MONTH) + 1;
        int year  = currentCal.get(Calendar.YEAR);

        Calendar firstDay = Calendar.getInstance();
        firstDay.set(year, month - 1, 1);
        int firstDayOfWeek = firstDay.get(Calendar.DAY_OF_WEEK) - 1; // 0=Dom

        Calendar lastDay = Calendar.getInstance();
        lastDay.set(year, month - 1, 1);
        int daysInMonth = lastDay.getActualMaximum(Calendar.DAY_OF_MONTH);

        int totalCells = firstDayOfWeek + daysInMonth;
        if (totalCells % 7 != 0) totalCells += 7 - (totalCells % 7);

        int[] days = new int[totalCells];
        for (int i = 0; i < firstDayOfWeek; i++) days[i] = 0;
        for (int i = 0; i < daysInMonth; i++) days[firstDayOfWeek + i] = i + 1;

        calendarAdapter = new CalendarDayAdapter(days, month, year, allEvents,
                this::showEventsFromDay);
        binding.recyclerViewCalendar.setAdapter(calendarAdapter);
        binding.recyclerViewCalendar.setLayoutManager(new GridLayoutManager(this, 7));
    }

    private void showEventsFromDay(int day, int month, int year) {
        calendarAdapter.setSelectedDay(day);

        Calendar selectedCal = Calendar.getInstance();
        selectedCal.set(year, month - 1, day, 0, 0, 0);
        selectedCal.set(Calendar.MILLISECOND, 0);

        List<Event> filtered = new ArrayList<>();
        for (Event event : allEvents) {
            Calendar next = NotificationHelper.getNextOccurrence(event);
            if (!next.before(selectedCal)) {
                filtered.add(event);
            }
        }

        filtered.sort((a, b) -> {
            Calendar ca = NotificationHelper.getNextOccurrence(a);
            Calendar cb = NotificationHelper.getNextOccurrence(b);
            return ca.compareTo(cb);
        });

        binding.tvSelectedDate.setVisibility(View.VISIBLE);
        binding.tvSelectedDate.setText(
                String.format("Eventos desde %02d/%02d/%d:", day, month, year));

        eventAdapter.updateEvents(filtered);
        binding.recyclerViewSelectedEvents.setVisibility(View.VISIBLE);
        binding.tvNoEvents.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
