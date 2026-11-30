package ru.edu.campus.service;

import ru.edu.campus.model.OccupiedSlot;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.strategy.RoomSelectionStrategy;
import ru.edu.campus.strategy.LectureStrategy;
import ru.edu.campus.strategy.ExamStrategy;
import ru.edu.campus.strategy.LabStrategy;
import ru.edu.campus.strategy.HybridStrategy;
import ru.edu.campus.observer.BookingEventPublisher;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
/**
 * Deliberately monolithic starter implementation.
 * It behaves correctly for the existing scenarios, but changing requirements is painful.
 * Students should diagnose the responsibilities themselves.
 */
public final class BookingService {
    private final List<Room> rooms;
    private final RoomAvailabilityProvider availabilityProvider;
    private final List<Booking> bookings = new ArrayList<>();
    private final Map<EventType, RoomSelectionStrategy> strategies;
    private final BookingEventPublisher eventPublisher;
    private long nextId = 1;

    public BookingService(List<Room> rooms, RoomAvailabilityProvider availabilityProvider) {
        this(rooms, availabilityProvider, new BookingEventPublisher());
    }

    public BookingService(List<Room> rooms,
                          RoomAvailabilityProvider availabilityProvider,
                          BookingEventPublisher eventPublisher) {
        this.rooms = List.copyOf(rooms);
        this.availabilityProvider = availabilityProvider;
        this.eventPublisher = eventPublisher;

        this.strategies = Map.of(
                EventType.LECTURE, new LectureStrategy(),
                EventType.EXAM, new ExamStrategy(),
                EventType.LAB, new LabStrategy(),
                EventType.HYBRID, new HybridStrategy()
        );
    }

    public Booking book(BookingRequest request) {
        RoomSelectionStrategy strategy = strategies.get(request.type());
        if (strategy == null) {
            throw new UnsupportedOperationException(
                    "Event type not supported: " + request.type()
            );
        }
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            boolean suitable = strategy.isSuitable(room, request);

            if (suitable && isFree(room, request)) {
                candidates.add(room);
            }
        }
        candidates.sort(Comparator.comparingInt(Room::capacity));
        if (candidates.isEmpty()) {
            throw new IllegalStateException("No suitable room available");
        }
        Booking booking = new Booking(nextId++, candidates.get(0), request);
        bookings.add(booking);
        eventPublisher.publishBookingCreated(booking);
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                eventPublisher.publishBookingCancelled(removed);
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        List<OccupiedSlot> occupiedSlots = availabilityProvider.getOccupiedSlots(request.date());
        for (OccupiedSlot slot : occupiedSlots) {
            if (slot.roomId().equals(room.id())
                    && slot.date().equals(request.date())
                    && overlap(request.start(), request.end(),
                    slot.start(), slot.end())) {
                return false;
            }
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                    current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        // Intervals are half-open: [start, end). Adjacent events do not collide.
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
