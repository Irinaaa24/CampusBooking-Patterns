package ru.edu.campus.observer;

import ru.edu.campus.model.Booking;

public interface BookingEventListener {
    void onBookingCreated(Booking booking);
    void onBookingCancelled(Booking booking);
}