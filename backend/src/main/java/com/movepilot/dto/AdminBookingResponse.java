
package com.movepilot.dto;

import com.movepilot.entity.Booking;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AdminBookingResponse(
        UUID id,
        String pickup,
        String destination,
        LocalDate movingDate,
        String truckSize,
        String name,
        String email,
        String phone,
        String notes,
        Booking.Status status,
        Instant createdAt
) {

    public static AdminBookingResponse from(Booking booking) {
        return new AdminBookingResponse(
                booking.getId(),
                booking.getPickup(),
                booking.getDestination(),
                booking.getMovingDate(),
                booking.getTruckSize(),
                booking.getName(),
                booking.getEmail(),
                booking.getPhone(),
                booking.getNotes(),
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }
}