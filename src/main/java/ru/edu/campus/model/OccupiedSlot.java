package ru.edu.campus.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record OccupiedSlot(
        String roomId,
        LocalDate date,
        LocalTime start,
        LocalTime end
) {
}