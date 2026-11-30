package ru.edu.campus.observer;

import ru.edu.campus.model.Booking;

public class NotificationSubscriber implements BookingEventListener {

    @Override
    public void onBookingCreated(Booking booking) {
        System.out.println("[notification] Confirmed " + booking.id()
                + " for " + booking.request().organizer());
    }

    @Override
    public void onBookingCancelled(Booking booking) {
        System.out.println("[notification] Cancelled " + booking.id());
    }
}
