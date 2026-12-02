package com.movepilot.integration;

import com.movepilot.dto.BookingRequest;
import com.movepilot.entity.Booking;
import com.movepilot.repository.BookingRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "ADMIN_BOOTSTRAP_ENABLED=false")
class BookingOptimisticLockingTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void shouldRejectConcurrentBookingUpdates() {

        // Create a temporary test booking
        BookingRequest request = new BookingRequest(
                "Dallas, TX",
                "Houston, TX",
                LocalDate.now().plusDays(30),
                "20 ft",
                "Optimistic Locking Test",
                "locking-test@example.com",
                "5551234567",
                "Temporary integration test booking"
        );

        Booking savedBooking =
                bookingRepository.save(new Booking(request));

        UUID bookingId = savedBooking.getId();

        // Create two independent persistence contexts
        EntityManager em1 =
                entityManagerFactory.createEntityManager();

        EntityManager em2 =
                entityManagerFactory.createEntityManager();

        try {
            // Start two independent transactions
            em1.getTransaction().begin();
            em2.getTransaction().begin();

            // Both transactions retrieve the same booking
            Booking booking1 =
                    em1.find(Booking.class, bookingId);

            Booking booking2 =
                    em2.find(Booking.class, bookingId);

            assertEquals(0L, booking1.getVersion());
            assertEquals(0L, booking2.getVersion());

            // Transaction A updates and commits successfully
            booking1.updateStatus(Booking.Status.QUOTED);
            em1.getTransaction().commit();

            // Transaction B attempts to update a stale booking
            booking2.updateStatus(Booking.Status.CANCELLED);

            assertThrows(
                    OptimisticLockException.class,
                    em2::flush
            );

            // Roll back the unsuccessful transaction
            if (em2.getTransaction().isActive()) {
                em2.getTransaction().rollback();
            }

            // Verify transaction A's changes were preserved
            Booking finalBooking = bookingRepository
                    .findById(bookingId)
                    .orElseThrow();

            assertEquals(
                    Booking.Status.QUOTED,
                    finalBooking.getStatus()
            );

            assertEquals(1L, finalBooking.getVersion());

        } finally {

            // Clean up any remaining transactions
            if (em1.getTransaction().isActive()) {
                em1.getTransaction().rollback();
            }

            if (em2.getTransaction().isActive()) {
                em2.getTransaction().rollback();
            }

            em1.close();
            em2.close();

            // Remove only the temporary test booking
            bookingRepository.deleteById(bookingId);
        }
    }
}
