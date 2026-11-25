package com.movepilot.entity;
import com.movepilot.dto.BookingRequest;
import jakarta.persistence.*;
import java.time.*;
import java.util.UUID;
@Entity @Table(name="bookings")
public class Booking {
 @Id private UUID id;
 @Column(length=200, nullable=false) private String pickup;
 @Column(length=200, nullable=false) private String destination;
 @Column(length=20, nullable=false) private String truckSize;
 @Column(length=120, nullable=false) private String name;
 @Column(length=254, nullable=false) private String email;
 @Column(length=25, nullable=false) private String phone;
 @Column(length=1000) private String notes;
 private LocalDate movingDate;
 private Instant createdAt;
 @Enumerated(EnumType.STRING) private Status status;
 public enum Status { REQUESTED, QUOTED, CONFIRMED, COMPLETED, CANCELLED }
 protected Booking() {}
 public Booking(BookingRequest r) {
  id=UUID.randomUUID(); pickup=r.pickup().trim(); destination=r.destination().trim(); movingDate=r.movingDate(); truckSize=r.truckSize(); name=r.name().trim(); email=r.email().trim(); phone=r.phone().trim(); notes=r.notes(); createdAt=Instant.now(); status=Status.REQUESTED;
 }
 public UUID getId(){return id;} public Status getStatus(){return status;}
}
