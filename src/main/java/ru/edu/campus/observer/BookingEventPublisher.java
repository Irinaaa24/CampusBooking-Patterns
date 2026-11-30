package ru.edu.campus.observer;

import ru.edu.campus.model.Booking;
import java.util.ArrayList;
import java.util.List;

public class BookingEventPublisher {
    private final List<BookingEventListener> listeners = new ArrayList<>();
    public void subscribe(BookingEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(BookingEventListener listener) {
        listeners.remove(listener);
    }

    public void publishBookingCreated(Booking booking) {
        for (BookingEventListener listener : listeners) {
            listener.onBookingCreated(booking);
        }
    }

    public void publishBookingCancelled(Booking booking) {
        for (BookingEventListener listener : listeners) {
            listener.onBookingCancelled(booking);
        }
    }
}
