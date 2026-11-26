package com.movepilot.dto;

import com.movepilot.entity.Booking;
import jakarta.validation.constraints.NotNull;

public record UpdateBookingStatusRequest(

        @NotNull(message = "Booking status is required")
        Booking.Status status

) {
}