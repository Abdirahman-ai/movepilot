
package com.movepilot.service;

import com.movepilot.dto.AdminBookingResponse;
import com.movepilot.dto.PageResponse;
import com.movepilot.entity.Booking;
import com.movepilot.repository.BookingRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private AdminBookingService adminBookingService;

    @Test
    void shouldReturnPaginatedBookings() {

        UUID id = UUID.randomUUID();

        Booking booking = mock(Booking.class);

        when(booking.getId()).thenReturn(id);
        when(booking.getName()).thenReturn("Test Customer");
        when(booking.getStatus())
                .thenReturn(Booking.Status.REQUESTED);

        PageRequest pageRequest = PageRequest.of(
                0,
                20,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        when(bookingRepository.findAll(pageRequest))
                .thenReturn(new PageImpl<>(
                        List.of(booking),
                        pageRequest,
                        1
                ));

        PageResponse<AdminBookingResponse> response =
                adminBookingService.getBookings(0, 20);

        assertEquals(1, response.content().size());
        assertEquals(1L, response.totalElements());
        assertEquals(0, response.page());
        assertEquals(20, response.size());
        assertEquals(id, response.content().get(0).id());
        assertEquals(
                "Test Customer",
                response.content().get(0).name()
        );

        verify(bookingRepository).findAll(pageRequest);
    }

    @Test
    void shouldReturnBookingById() {

        UUID id = UUID.randomUUID();

        Booking booking = mock(Booking.class);

        when(booking.getId()).thenReturn(id);
        when(booking.getStatus())
                .thenReturn(Booking.Status.REQUESTED);

        when(bookingRepository.findById(id))
                .thenReturn(Optional.of(booking));

        AdminBookingResponse response =
                adminBookingService.getBookingById(id);

        assertEquals(id, response.id());
        assertEquals(
                Booking.Status.REQUESTED,
                response.status()
        );
    }

    @Test
    void shouldReturnNotFoundForMissingBooking() {

        UUID id = UUID.randomUUID();

        when(bookingRepository.findById(id))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> adminBookingService.getBookingById(id)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectNegativePageNumber() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> adminBookingService.getBookings(-1, 20)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void shouldRejectExcessivePageSize() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> adminBookingService.getBookings(0, 500)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void shouldRejectZeroPageSize() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> adminBookingService.getBookings(0, 0)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void shouldReturnEmptyPageWhenNoBookingsExist() {

        when(bookingRepository.findAll(any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(0);

                    return new PageImpl<>(
                            List.of(),
                            pageable,
                            0
                    );
                });

        PageResponse<AdminBookingResponse> response =
                adminBookingService.getBookings(0, 20);

        assertTrue(response.content().isEmpty());
        assertEquals(0L, response.totalElements());
    }
}
