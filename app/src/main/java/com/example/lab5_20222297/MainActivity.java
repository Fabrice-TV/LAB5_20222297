package com.example.lab5_20222297;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab5_20222297.adapter.EventAdapter;
import com.example.lab5_20222297.databinding.ActivityMainBinding;
import com.example.lab5_20222297.model.Event;
import com.example.lab5_20222297.notification.NotificationHelper;
import com.example.lab5_20222297.repository.EventRepository;

import java.util.List;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {

    private ActivityMainBinding binding;
    private EventRepository repository;
    private EventAdapter adapter;

    private final ActivityResultLauncher<String> notifPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> { /* resultado manejado */ });

    private final ActivityResultLauncher<Intent> addEditLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> loadEvents());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Recordatorios");
        }

        repository = new EventRepository(this);
        NotificationHelper.createChannels(this);
        requestNotifPermission();

        binding.recyclerViewEvents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventAdapter(new java.util.ArrayList<>(), this);
        binding.recyclerViewEvents.setAdapter(adapter);

        binding.fabAddEvent.setOnClickListener(v ->
                addEditLauncher.launch(new Intent(this, AddEditEventActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void requestNotifPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void loadEvents() {
        List<Event> events = repository.getAllEvents();
        adapter.updateEvents(events);
        if (events.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.recyclerViewEvents.setVisibility(View.GONE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.recyclerViewEvents.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_calendar) {
            startActivity(new Intent(this, CalendarActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onEditClick(Event event) {
        Intent intent = new Intent(this, AddEditEventActivity.class);
        intent.putExtra("event_id", event.getId());
        addEditLauncher.launch(intent);
    }

    @Override
    public void onDeleteClick(Event event) {
        NotificationHelper.cancelNotification(this, event);
        repository.deleteEvent(event.getId());
        loadEvents();
    }
}