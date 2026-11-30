package ru.edu.campus.observer;

import ru.edu.campus.model.Booking;

public class BookingLogSubscriber implements BookingEventListener {

    @Override
    public void onBookingCreated(Booking booking) {
        System.out.println("[log] Booking created: " + booking.id()
                + " | Room: " + booking.room().id()
                + " | Organizer: " + booking.request().organizer());
    }

    @Override
    public void onBookingCancelled(Booking booking) {
        System.out.println("[log] Booking cancelled: " + booking.id()
                + " | Room: " + booking.room().id());
    }
}
