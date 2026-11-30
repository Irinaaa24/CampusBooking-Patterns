package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.LegacyTimetableAdapter;
import ru.edu.campus.service.ModernTimetableAdapter;
import ru.edu.campus.service.ReceiptFormatter;
import ru.edu.campus.service.RoomAvailabilityProvider;
import java.time.LocalDate;
import java.time.LocalTime;
import ru.edu.campus.observer.BookingEventPublisher;
import ru.edu.campus.observer.NotificationSubscriber;
import ru.edu.campus.observer.BookingLogSubscriber;
import ru.edu.campus.observer.BookingStatisticsSubscriber;

public final class App {
    public static void main(String[] args) {
        String providerType = "modern";

        RoomAvailabilityProvider availabilityProvider;

        if (providerType.equalsIgnoreCase("modern")) {
            availabilityProvider =
                    new ModernTimetableAdapter(new ModernTimetableApi());
        } else {
            availabilityProvider =
                    new LegacyTimetableAdapter(new LegacyTimetableApi());
        }

        BookingEventPublisher eventPublisher = new BookingEventPublisher();
        eventPublisher.subscribe(new NotificationSubscriber());
        eventPublisher.subscribe(new BookingLogSubscriber());
        eventPublisher.subscribe(new BookingStatisticsSubscriber());

        BookingService bookingService =
                new BookingService(DemoData.rooms(), availabilityProvider, eventPublisher);
        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);

        var lecture = bookingService.book(new BookingRequest(
            EventType.LECTURE, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova"));
        var exam = bookingService.book(new BookingRequest(
            EventType.EXAM, 21, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Prof. Petrov"));
        var lab = bookingService.book(new BookingRequest(
            EventType.LAB, 16, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "Assistant Kim"));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));
        System.out.println("\n--- Booking cancellation ---");
        bookingService.cancel(exam.id());
    }
}
