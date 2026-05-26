package com.example.lab5_20222297;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab5_20222297.databinding.ActivityAddEditEventBinding;
import com.example.lab5_20222297.model.Event;
import com.example.lab5_20222297.notification.NotificationHelper;
import com.example.lab5_20222297.repository.EventRepository;

import java.util.Calendar;

public class AddEditEventActivity extends AppCompatActivity {

    private ActivityAddEditEventBinding binding;
    private EventRepository repository;
    private Event editingEvent = null;

    private int selDay = -1, selMonth = -1, selYear = -1;
    private int selHour = -1, selMinute = -1;

    private static final int[] NOTIF_DAYS   = {1, 3, 7, 0};
    private static final String[] NOTIF_LABELS = {
            "1 día antes", "3 días antes", "1 semana antes", "El mismo día"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditEventBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        repository = new EventRepository(this);
        setupSpinner();

        String eventId = getIntent().getStringExtra("event_id");
        if (eventId != null) {
            loadEvent(eventId);
        } else {
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle("Agregar evento");
        }

        binding.btnPickDate.setOnClickListener(v -> showDatePicker());

        binding.switchIncludeTime.setOnCheckedChangeListener((btn, isChecked) -> {
            binding.btnPickTime.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked) { selHour = -1; selMinute = -1; }
        });

        binding.btnPickTime.setOnClickListener(v -> showTimePicker());
        binding.btnSave.setOnClickListener(v -> saveEvent());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, NOTIF_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerNotification.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int y = selYear  > 0 ? selYear  : cal.get(Calendar.YEAR);
        int m = selMonth > 0 ? selMonth - 1 : cal.get(Calendar.MONTH);
        int d = selDay   > 0 ? selDay   : cal.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (dp, year, month, day) -> {
            selYear  = year;
            selMonth = month + 1;
            selDay   = day;
            binding.btnPickDate.setText(
                    String.format("%02d/%02d/%d", day, month + 1, year));
        }, y, m, d).show();
    }

    private void showTimePicker() {
        int h = selHour   >= 0 ? selHour   : 9;
        int min = selMinute >= 0 ? selMinute : 0;

        new TimePickerDialog(this, (tp, hour, minute) -> {
            selHour   = hour;
            selMinute = minute;
            binding.btnPickTime.setText(String.format("%02d:%02d", hour, minute));
        }, h, min, true).show();
    }

    private void saveEvent() {
        String name = binding.etEventName.getText() != null
                ? binding.etEventName.getText().toString().trim() : "";

        if (name.isEmpty()) {
            binding.tilEventName.setError("Ingresa el nombre del evento");
            return;
        }
        binding.tilEventName.setError(null);

        if (selDay < 0 || selMonth < 0 || selYear < 0) {
            Toast.makeText(this, "Selecciona una fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        String periodicity = binding.rbAnnual.isChecked()
                ? Event.PERIODICITY_ANNUAL : Event.PERIODICITY_ONCE;

        int notifDays = NOTIF_DAYS[binding.spinnerNotification.getSelectedItemPosition()];

        Event event = editingEvent != null ? editingEvent : new Event();

        if (editingEvent != null) {
            NotificationHelper.cancelNotification(this, editingEvent);
        }

        event.setName(name);
        event.setDay(selDay);
        event.setMonth(selMonth);
        event.setYear(selYear);
        event.setHour(selHour);
        event.setMinute(selMinute);
        event.setPeriodicity(periodicity);
        event.setNotificationDaysBefore(notifDays);

        repository.saveEvent(event);
        NotificationHelper.scheduleNotification(this, event);

        setResult(RESULT_OK);
        finish();
    }

    private void loadEvent(String eventId) {
        editingEvent = repository.getEventById(eventId);
        if (editingEvent == null) { finish(); return; }

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Editar evento");

        binding.etEventName.setText(editingEvent.getName());

        selDay   = editingEvent.getDay();
        selMonth = editingEvent.getMonth();
        selYear  = editingEvent.getYear();
        binding.btnPickDate.setText(
                String.format("%02d/%02d/%d", selDay, selMonth, selYear));

        if (editingEvent.hasTime()) {
            selHour   = editingEvent.getHour();
            selMinute = editingEvent.getMinute();
            binding.switchIncludeTime.setChecked(true);
            binding.btnPickTime.setVisibility(View.VISIBLE);
            binding.btnPickTime.setText(String.format("%02d:%02d", selHour, selMinute));
        }

        if (Event.PERIODICITY_ANNUAL.equals(editingEvent.getPeriodicity())) {
            binding.rbAnnual.setChecked(true);
        } else {
            binding.rbOnce.setChecked(true);
        }

        int notifDays = editingEvent.getNotificationDaysBefore();
        for (int i = 0; i < NOTIF_DAYS.length; i++) {
            if (NOTIF_DAYS[i] == notifDays) {
                binding.spinnerNotification.setSelection(i);
                break;
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
