package ru.edu.campus.service;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;
import ru.edu.campus.model.OccupiedSlot;
import java.time.LocalDate;
import java.util.List;

public class ModernTimetableAdapter implements RoomAvailabilityProvider {
    private final ModernTimetableApi modernApi;
    public ModernTimetableAdapter(ModernTimetableApi modernApi) {
        this.modernApi = modernApi;
    }
    @Override
    public List<OccupiedSlot> getOccupiedSlots(LocalDate date) {
        List<ScheduleSlot> slots = modernApi.occupiedSlots(date);

        return slots.stream()
                .map(slot -> new OccupiedSlot(
                        slot.roomId(),
                        slot.date(),
                        slot.start(),
                        slot.end()
                ))
                .toList();
    }
}