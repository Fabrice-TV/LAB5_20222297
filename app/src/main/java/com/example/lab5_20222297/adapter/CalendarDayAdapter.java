package com.example.lab5_20222297.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5_20222297.R;
import com.example.lab5_20222297.databinding.ItemCalendarDayBinding;
import com.example.lab5_20222297.model.Event;

import java.util.Calendar;
import java.util.List;

public class CalendarDayAdapter extends RecyclerView.Adapter<CalendarDayAdapter.DayViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(int day, int month, int year);
    }

    private final int[] days;
    private final int month;
    private final int year;
    private final List<Event> events;
    private final OnDayClickListener listener;
    private int selectedDay = -1;

    public CalendarDayAdapter(int[] days, int month, int year,
                               List<Event> events, OnDayClickListener listener) {
        this.days     = days;
        this.month    = month;
        this.year     = year;
        this.events   = events;
        this.listener = listener;
    }

    public void setSelectedDay(int day) {
        this.selectedDay = day;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCalendarDayBinding binding = ItemCalendarDayBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DayViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        holder.bind(days[position]);
    }

    @Override
    public int getItemCount() {
        return days.length;
    }

    class DayViewHolder extends RecyclerView.ViewHolder {

        private final ItemCalendarDayBinding binding;

        DayViewHolder(ItemCalendarDayBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(int day) {
            if (day <= 0) {
                binding.tvDay.setText("");
                binding.tvDay.setBackground(null);
                binding.tvDay.setTextColor(Color.BLACK);
                binding.dotAnnual.setVisibility(View.GONE);
                binding.dotOnce.setVisibility(View.GONE);
                binding.getRoot().setOnClickListener(null);
                return;
            }

            binding.tvDay.setText(String.valueOf(day));

            Calendar today = Calendar.getInstance();
            boolean isToday    = day == today.get(Calendar.DAY_OF_MONTH)
                    && month == today.get(Calendar.MONTH) + 1
                    && year  == today.get(Calendar.YEAR);
            boolean isSelected = (day == selectedDay);

            if (isSelected) {
                binding.tvDay.setBackgroundResource(R.drawable.bg_selected_day);
                binding.tvDay.setTextColor(Color.WHITE);
            } else if (isToday) {
                binding.tvDay.setBackgroundResource(R.drawable.bg_today);
                binding.tvDay.setTextColor(binding.getRoot().getContext()
                        .getColor(R.color.day_today));
            } else {
                binding.tvDay.setBackground(null);
                binding.tvDay.setTextColor(Color.BLACK);
            }

            boolean hasAnnual = false;
            boolean hasOnce   = false;
            for (Event event : events) {
                if (event.getDay() == day && event.getMonth() == month) {
                    if (Event.PERIODICITY_ANNUAL.equals(event.getPeriodicity())) {
                        hasAnnual = true;
                    } else if (event.getYear() == year) {
                        hasOnce = true;
                    }
                }
            }

            binding.dotAnnual.setVisibility(hasAnnual ? View.VISIBLE : View.GONE);
            binding.dotOnce.setVisibility(hasOnce   ? View.VISIBLE : View.GONE);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onDayClick(day, month, year);
            });
        }
    }
}
