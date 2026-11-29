package ru.edu.campus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.LegacyTimetableAdapter;
import ru.edu.campus.service.ModernTimetableAdapter;
import ru.edu.campus.service.ReceiptFormatter;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private BookingService service;

    @BeforeEach
    void prepare() {
        service = new BookingService(
                DemoData.rooms(),
                new LegacyTimetableAdapter(new LegacyTimetableApi())
        );
    }
    private BookingRequest request(EventType type, int attendees, String start, String end) {
        return new BookingRequest(
                type,
                attendees,
                day,
                LocalTime.parse(start),
                LocalTime.parse(end),
                "Test Organizer"
        );
    }

    @Test
    void lectureSelectsSmallestFreeRoom() {
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void externalBusySlotIsRespected() {
        assertEquals("E201", service.book(request(EventType.LECTURE, 25, "09:30", "10:00")).room().id());
    }

    @Test
    void examRequiresTwoSeatsPerAttendee() {
        assertEquals("D401", service.book(request(EventType.EXAM, 21, "11:00", "12:00")).room().id());
    }

    @Test
    void labUsesComputerLab() {
        assertEquals("B201", service.book(request(EventType.LAB, 16, "12:00", "13:00")).room().id());
    }

    @Test
    void endOfBusySlotCanBeNextStart() {
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "10:30", "11:00")).room().id());
    }

    @Test
    void existingBookingBlocksItsRoom() {
        service.book(request(EventType.LECTURE, 25, "11:00", "12:00"));
        assertEquals("E201", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void cancellationReleasesRoom() {
        Booking first = service.book(request(EventType.LECTURE, 25, "11:00", "12:00"));
        assertTrue(service.cancel(first.id()));
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void rejectsInvalidTimeWindow() {
        assertThrows(IllegalArgumentException.class,
            () -> request(EventType.LECTURE, 20, "12:00", "11:00"));
    }

    @Test
    void receiptIsSimpleAndDeterministic() {
        Booking booking = service.book(request(EventType.LECTURE, 25, "11:00", "12:00"));
        assertEquals("Booking #1 | Room A101 | 11:00-12:00", new ReceiptFormatter().format(booking));
    }
    @Test
    void hybridSelectsSmallestSuitableRoom() {
        assertEquals("A101",
                service.book(request(EventType.HYBRID, 25, "11:00", "12:00"))
                        .room().id());
    }

    @Test
    void hybridSkipsBusySmallestSuitableRoom() {
        assertEquals("E201",
                service.book(request(EventType.HYBRID, 25, "09:30", "10:00"))
                        .room().id());
    }
    @Test
    void legacyAndModernApisSelectSameRoomForLecture() {
        BookingService legacyService = new BookingService(
                DemoData.rooms(),
                new LegacyTimetableAdapter(new LegacyTimetableApi())
        );

        BookingService modernService = new BookingService(
                DemoData.rooms(),
                new ModernTimetableAdapter(new ModernTimetableApi())
        );

        BookingRequest lectureRequest =
                request(EventType.LECTURE, 25, "09:30", "10:00");

        String legacyRoom = legacyService.book(lectureRequest).room().id();
        String modernRoom = modernService.book(lectureRequest).room().id();

        assertEquals("E201", legacyRoom);
        assertEquals(legacyRoom, modernRoom);
    }

    @Test
    void legacyAndModernApisSelectSameRoomForHybrid() {
        BookingService legacyService = new BookingService(
                DemoData.rooms(),
                new LegacyTimetableAdapter(new LegacyTimetableApi())
        );

        BookingService modernService = new BookingService(
                DemoData.rooms(),
                new ModernTimetableAdapter(new ModernTimetableApi())
        );

        BookingRequest hybridRequest =
                request(EventType.HYBRID, 25, "09:30", "10:00");

        String legacyRoom = legacyService.book(hybridRequest).room().id();
        String modernRoom = modernService.book(hybridRequest).room().id();

        assertEquals("E201", legacyRoom);
        assertEquals(legacyRoom, modernRoom);
    }
}
