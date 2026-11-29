package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.OccupiedSlot;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LegacyTimetableAdapter implements RoomAvailabilityProvider {
    private final LegacyTimetableApi legacyApi;
    public LegacyTimetableAdapter(LegacyTimetableApi legacyApi) {
        this.legacyApi = legacyApi;
    }

    @Override
    public List<OccupiedSlot> getOccupiedSlots(LocalDate date) {
        Map<String, String> occupied =
                legacyApi.loadBusyHours(date.toString());
        List<OccupiedSlot> result = new ArrayList<>();
        for (Map.Entry<String, String> entry : occupied.entrySet()) {
            String roomId = entry.getKey();
            String text = entry.getValue();
            if (text == null || text.isBlank()) {
                continue;
            }
            for (String interval : text.split(";")) {
                String[] parts = interval.trim().split("-");

                LocalTime start = LocalTime.parse(parts[0]);
                LocalTime end = LocalTime.parse(parts[1]);

                result.add(new OccupiedSlot(
                        roomId, date, start, end
                ));
            }
        }
        return result;
    }
}