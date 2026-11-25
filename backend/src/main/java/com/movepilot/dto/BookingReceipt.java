package com.movepilot.dto;
import java.util.UUID;
import com.movepilot.entity.Booking.Status;
public record BookingReceipt(UUID id, Status status) {}
