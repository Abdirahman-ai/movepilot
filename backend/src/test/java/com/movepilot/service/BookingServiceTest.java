package com.movepilot.service;
import com.movepilot.dto.BookingRequest;
import com.movepilot.entity.Booking;
import com.movepilot.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
class BookingServiceTest {
 @Test void newBookingStartsAsRequested(){
  BookingRepository repo=mock(BookingRepository.class);
  when(repo.save(any(Booking.class))).thenAnswer(i->i.getArgument(0));
  var receipt=new BookingService(repo).create(new BookingRequest("Houston, TX","Dallas, TX",LocalDate.now().plusDays(5),"15 ft","Test Customer","test@example.com","5551234567",null));
  assertNotNull(receipt.id()); assertEquals(Booking.Status.REQUESTED,receipt.status()); verify(repo).save(any(Booking.class));
 }
}
