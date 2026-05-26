package com.example.lab5_20222297.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5_20222297.R;
import com.example.lab5_20222297.databinding.ItemEventBinding;
import com.example.lab5_20222297.model.Event;
import com.example.lab5_20222297.notification.NotificationHelper;

import java.util.Calendar;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    private List<Event> events;
    private final OnEventClickListener listener;

    public EventAdapter(List<Event> events, OnEventClickListener listener) {
        this.events = events;
        this.listener = listener;
    }

    public void updateEvents(List<Event> newEvents) {
        this.events = newEvents;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new EventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(events.get(position));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    class EventViewHolder extends RecyclerView.ViewHolder {

        private final ItemEventBinding binding;

        EventViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Event event) {
            Context ctx = binding.getRoot().getContext();
            boolean isAnnual = Event.PERIODICITY_ANNUAL.equals(event.getPeriodicity());

            // Barra lateral de color: verde = anual, azul = única vez
            int indicatorColor = ContextCompat.getColor(ctx,
                    isAnnual ? R.color.annual_event : R.color.once_event);
            binding.viewColorIndicator.setBackgroundColor(indicatorColor);

            // Texto de periodicidad con color
            binding.tvEventPeriodicity.setText(isAnnual ? "Anual" : "Única vez");
            binding.tvEventPeriodicity.setTextColor(indicatorColor);

            binding.tvEventName.setText(event.getName());

            String dateStr = String.format("%02d/%02d/%d",
                    event.getDay(), event.getMonth(), event.getYear());
            if (event.hasTime()) {
                dateStr += String.format("  %02d:%02d", event.getHour(), event.getMinute());
            }
            binding.tvEventDate.setText(dateStr);
            binding.tvRemainingTime.setText(getRemainingText(event));

            binding.btnDelete.setOnClickListener(v -> listener.onDeleteClick(event));
            binding.getRoot().setOnClickListener(v -> listener.onEditClick(event));
        }

        private String getRemainingText(Event event) {
            Calendar next = NotificationHelper.getNextOccurrence(event);
            long diffMillis = next.getTimeInMillis() - System.currentTimeMillis();

            if (diffMillis < 0) {
                return "Pasado";
            }
            long diffDays  = diffMillis / (1000L * 60 * 60 * 24);
            long diffHours = diffMillis / (1000L * 60 * 60);

            if (diffDays > 1)  return diffDays + " días";
            if (diffDays == 1) return "1 día";
            if (diffHours > 0) return diffHours + " horas";
            return "Hoy";
        }
    }
}
