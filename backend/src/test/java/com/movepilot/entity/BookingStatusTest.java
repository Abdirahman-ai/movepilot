
package com.movepilot.entity;

import com.movepilot.dto.BookingRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingStatusTest {

    private Booking createBooking() {
        return new Booking(new BookingRequest(
                "Dallas, TX",
                "Houston, TX",
                LocalDate.now().plusDays(30),
                "20 ft",
                "Test Customer",
                "test@example.com",
                "5551234567",
                "Automated status transition test"
        ));
    }

    @Test
    void shouldInitializeBookingWithRequestedStatus() {

        Booking booking = createBooking();

        assertEquals(
                Booking.Status.REQUESTED,
                booking.getStatus()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "REQUESTED, QUOTED",
            "REQUESTED, CANCELLED",
            "QUOTED, CONFIRMED",
            "QUOTED, CANCELLED",
            "CONFIRMED, COMPLETED",
            "CONFIRMED, CANCELLED"
    })
    void shouldAllowValidTransitions(
            Booking.Status current,
            Booking.Status next
    ) {
        assertTrue(current.canTransitionTo(next));
    }

    @ParameterizedTest
    @CsvSource({
            "REQUESTED, CONFIRMED",
            "REQUESTED, COMPLETED",
            "QUOTED, REQUESTED",
            "QUOTED, COMPLETED",
            "CONFIRMED, REQUESTED",
            "CONFIRMED, QUOTED",
            "COMPLETED, REQUESTED",
            "COMPLETED, QUOTED",
            "COMPLETED, CONFIRMED",
            "COMPLETED, CANCELLED",
            "CANCELLED, REQUESTED",
            "CANCELLED, QUOTED",
            "CANCELLED, CONFIRMED",
            "CANCELLED, COMPLETED"
    })
    void shouldRejectInvalidTransitions(
            Booking.Status current,
            Booking.Status next
    ) {
        assertFalse(current.canTransitionTo(next));
    }

    @ParameterizedTest
    @EnumSource(Booking.Status.class)
    void shouldAllowSameStatus(Booking.Status status) {

        assertTrue(status.canTransitionTo(status));
    }

    @ParameterizedTest
    @EnumSource(Booking.Status.class)
    void shouldRejectNullStatus(Booking.Status status) {

        assertFalse(status.canTransitionTo(null));
    }

    @Test
    void shouldCompleteBookingLifecycle() {

        Booking booking = createBooking();

        booking.updateStatus(Booking.Status.QUOTED);
        booking.updateStatus(Booking.Status.CONFIRMED);
        booking.updateStatus(Booking.Status.COMPLETED);

        assertEquals(
                Booking.Status.COMPLETED,
                booking.getStatus()
        );
    }

    @Test
    void shouldRejectInvalidUpdateAndPreserveStatus() {

        Booking booking = createBooking();

        assertThrows(
                IllegalStateException.class,
                () -> booking.updateStatus(
                        Booking.Status.COMPLETED
                )
        );

        assertEquals(
                Booking.Status.REQUESTED,
                booking.getStatus()
        );
    }

    @Test
    void shouldPreventReopeningCancelledBooking() {

        Booking booking = createBooking();

        booking.updateStatus(Booking.Status.CANCELLED);

        assertThrows(
                IllegalStateException.class,
                () -> booking.updateStatus(
                        Booking.Status.REQUESTED
                )
        );

        assertEquals(
                Booking.Status.CANCELLED,
                booking.getStatus()
        );
    }
}
