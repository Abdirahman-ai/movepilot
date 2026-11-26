package com.movepilot.entity;

import com.movepilot.dto.BookingRequest;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(length = 200, nullable = false)
    private String pickup;

    @Column(length = 200, nullable = false)
    private String destination;

    @Column(length = 20, nullable = false)
    private String truckSize;

    @Column(length = 120, nullable = false)
    private String name;

    @Column(length = 254, nullable = false)
    private String email;

    @Column(length = 25, nullable = false)
    private String phone;

    @Column(length = 1000)
    private String notes;

    private LocalDate movingDate;

    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status {
        REQUESTED,
        QUOTED,
        CONFIRMED,
        COMPLETED,
        CANCELLED;

        public boolean canTransitionTo(Status next) {

            if (next == null) {
                return false;
            }

            if (this == next) {
                return true;
            }

            return switch (this) {
                case REQUESTED ->
                        next == QUOTED || next == CANCELLED;

                case QUOTED ->
                        next == CONFIRMED || next == CANCELLED;

                case CONFIRMED ->
                        next == COMPLETED || next == CANCELLED;

                case COMPLETED, CANCELLED -> false;
            };
        }   
    }
    public void updateStatus(Status newStatus) {

        if (!status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Cannot change booking status from "
                            + status + " to " + newStatus
            );
        }

        this.status = newStatus;
    }

    protected Booking() {
    }

    public Booking(BookingRequest r) {
        id = UUID.randomUUID();
        pickup = r.pickup().trim();
        destination = r.destination().trim();
        movingDate = r.movingDate();
        truckSize = r.truckSize();
        name = r.name().trim();
        email = r.email().trim();
        phone = r.phone().trim();
        notes = r.notes();
        createdAt = Instant.now();
        status = Status.REQUESTED;
    }

    public UUID getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public String getPickup() {
        return pickup;
    }

    public String getDestination() {
        return destination;
    }

    public String getTruckSize() {
        return truckSize;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDate getMovingDate() {
        return movingDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }
}
