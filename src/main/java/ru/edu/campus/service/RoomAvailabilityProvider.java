package ru.edu.campus.service;

import ru.edu.campus.model.OccupiedSlot;
import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityProvider {
    List<OccupiedSlot> getOccupiedSlots(LocalDate date);
}