package com.movepilot.controller;
import com.movepilot.dto.*;
import com.movepilot.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/bookings")
public class BookingController {
 private final BookingService service;
 public BookingController(BookingService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public BookingReceipt create(@Valid @RequestBody BookingRequest request){return service.create(request);}
}
