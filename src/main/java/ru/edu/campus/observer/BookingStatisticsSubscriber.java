package ru.edu.campus.observer;

import ru.edu.campus.model.Booking;

public class BookingStatisticsSubscriber implements BookingEventListener {
    private int createdCount = 0;
    private int cancelledCount = 0;

    @Override
    public void onBookingCreated(Booking booking) {
        createdCount++;
        System.out.println("[statistics] Total created: " + createdCount);
    }

    @Override
    public void onBookingCancelled(Booking booking) {
        cancelledCount++;
        System.out.println("[statistics] Total cancelled: " + cancelledCount);
    }
}
