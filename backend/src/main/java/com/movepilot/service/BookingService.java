package com.movepilot.service;
import com.movepilot.dto.*;
import com.movepilot.entity.Booking;
import com.movepilot.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class BookingService {
 private final BookingRepository repository;
 public BookingService(BookingRepository repository){this.repository=repository;}
 @Transactional public BookingReceipt create(BookingRequest request){
  Booking b=repository.save(new Booking(request)); return new BookingReceipt(b.getId(),b.getStatus());
 }
}
