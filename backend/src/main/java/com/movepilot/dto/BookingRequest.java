package com.movepilot.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record BookingRequest(
 @NotBlank @Size(max=200) String pickup,
 @NotBlank @Size(max=200) String destination,
 @NotNull @FutureOrPresent LocalDate movingDate,
 @NotBlank @Pattern(regexp="10 ft|15 ft|20 ft|26 ft|Not sure") String truckSize,
 @NotBlank @Size(max=120) String name,
 @NotBlank @Email @Size(max=254) String email,
 @NotBlank @Pattern(regexp="[+0-9() .-]{7,25}") String phone,
 @Size(max=1000) String notes) {}
