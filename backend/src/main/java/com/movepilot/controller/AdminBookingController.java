package com.movepilot.controller;

import com.movepilot.dto.AdminBookingResponse;
import com.movepilot.dto.PageResponse;
import com.movepilot.service.AdminBookingService;
import org.springframework.web.bind.annotation.*;
import com.movepilot.dto.UpdateBookingStatusRequest;
import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingController {

    private final AdminBookingService adminBookingService;

    public AdminBookingController(
            AdminBookingService adminBookingService
    ) {
        this.adminBookingService = adminBookingService;
    }

    @GetMapping
    public PageResponse<AdminBookingResponse> getBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return adminBookingService.getBookings(page, size);
    }

    @GetMapping("/{id}")
    public AdminBookingResponse getBookingById(
            @PathVariable UUID id
    ) {
        return adminBookingService.getBookingById(id);
    }

    @PatchMapping("/{id}/status")
    public AdminBookingResponse updateBookingStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBookingStatusRequest request
    ) {

        return adminBookingService.updateBookingStatus(
                id,
                request.status()
        );
    }
}
