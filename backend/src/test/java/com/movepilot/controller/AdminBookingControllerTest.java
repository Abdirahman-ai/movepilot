
package com.movepilot.controller;

import com.movepilot.dto.AdminBookingResponse;
import com.movepilot.dto.PageResponse;
import com.movepilot.entity.Booking;
import com.movepilot.security.AdminUserDetailsService;
import com.movepilot.security.SecurityConfig;
import com.movepilot.service.AdminBookingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(AdminBookingController.class)
@Import(SecurityConfig.class)
class AdminBookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminBookingService adminBookingService;

    @MockitoBean
    private AdminUserDetailsService adminUserDetailsService;
        
        private AdminBookingResponse createTestBooking(UUID id) {
                return createTestBooking(id, Booking.Status.REQUESTED);
        }

        private AdminBookingResponse createTestBooking(
                UUID id,
                Booking.Status status
        ) {
        return new AdminBookingResponse(
                id,
                "Dallas, TX",
                "Houston, TX",
                LocalDate.now().plusDays(30),
                "20 ft",
                "Test Customer",
                "customer@example.com",
                "5551234567",
                "Test booking",
                status,
                Instant.now()
        );
        }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnBookingsForAdministrator()
            throws Exception {

        UUID id = UUID.randomUUID();

        PageResponse<AdminBookingResponse> response =
                new PageResponse<>(
                        List.of(createTestBooking(id)),
                        0,
                        20,
                        1,
                        1,
                        true,
                        true
                );

        when(adminBookingService.getBookings(0, 20))
                .thenReturn(response);

        mockMvc.perform(get("/api/admin/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id")
                        .value(id.toString()))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Test Customer"))
                .andExpect(jsonPath("$.totalElements")
                        .value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAcceptPaginationParameters()
            throws Exception {

        when(adminBookingService.getBookings(1, 5))
                .thenReturn(new PageResponse<>(
                        List.of(),
                        1,
                        5,
                        0,
                        0,
                        false,
                        true
                ));

        mockMvc.perform(get("/api/admin/bookings")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(adminBookingService).getBookings(1, 5);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnIndividualBooking()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.getBookingById(id))
                .thenReturn(createTestBooking(id));

        mockMvc.perform(get("/api/admin/bookings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(id.toString()))
                .andExpect(jsonPath("$.status")
                        .value("REQUESTED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturn404ForMissingBooking()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.getBookingById(id))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        mockMvc.perform(get("/api/admin/bookings/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectInvalidBookingId()
            throws Exception {

        mockMvc.perform(get("/api/admin/bookings/invalid-id"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminBookingService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectInvalidPagination()
            throws Exception {

        when(adminBookingService.getBookings(-1, 20))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid pagination parameters"
                ));

        mockMvc.perform(get("/api/admin/bookings")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUnauthenticatedRequests()
            throws Exception {

        mockMvc.perform(get("/api/admin/bookings"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminBookingService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldRejectNonAdministratorRequests()
            throws Exception {

        mockMvc.perform(get("/api/admin/bookings"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminBookingService);
    }


    // ==========================================
    // BOOKING STATUS UPDATE TESTS
    // ==========================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateBookingStatusSuccessfully()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.updateBookingStatus(
                id, Booking.Status.QUOTED))
                .thenReturn(createTestBooking(
                        id, Booking.Status.QUOTED));

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("QUOTED"));

        verify(adminBookingService).updateBookingStatus(
                id, Booking.Status.QUOTED);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowSameStatusUpdate()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.updateBookingStatus(
                id, Booking.Status.REQUESTED))
                .thenReturn(createTestBooking(id));

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "REQUESTED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REQUESTED"));

        verify(adminBookingService).updateBookingStatus(
                id, Booking.Status.REQUESTED);
    }







    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectMissingStatus()
            throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminBookingService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectInvalidStatusValue()
            throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "INVALID_STATUS"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminBookingService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectInvalidBookingIdForStatusUpdate()
            throws Exception {

        mockMvc.perform(patch(
                        "/api/admin/bookings/{id}/status",
                        "invalid-id")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminBookingService);
    }




    @Test
    void shouldRejectUnauthenticatedStatusUpdate()
            throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminBookingService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldRejectNonAdministratorStatusUpdate()
            throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminBookingService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectStatusUpdateWithoutCsrfToken()
            throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminBookingService);
    }





    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturn404WhenUpdatingMissingBooking()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.updateBookingStatus(
                id, Booking.Status.QUOTED))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isNotFound());

        verify(adminBookingService).updateBookingStatus(
                id, Booking.Status.QUOTED);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturn409ForInvalidStatusTransition()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.updateBookingStatus(
                id, Booking.Status.COMPLETED))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Invalid status transition"
                ));

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "COMPLETED"}
                                """))
                .andExpect(status().isConflict());

        verify(adminBookingService).updateBookingStatus(
                id, Booking.Status.COMPLETED);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturn409ForOptimisticLockingConflict()
            throws Exception {

        UUID id = UUID.randomUUID();

        when(adminBookingService.updateBookingStatus(
                id, Booking.Status.QUOTED))
                .thenThrow(new OptimisticLockingFailureException(
                        "Concurrent booking update detected"
                ));

        mockMvc.perform(patch("/api/admin/bookings/{id}/status", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "QUOTED"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "This booking was modified by another request. "
                        + "Refresh the booking and try again."
                ));

        verify(adminBookingService).updateBookingStatus(
                id, Booking.Status.QUOTED);
    }

}
