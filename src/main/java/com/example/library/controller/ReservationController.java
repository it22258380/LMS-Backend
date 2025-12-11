package com.example.library.controller;

import com.example.library.DTO.ReservationRequest;
import com.example.library.DTO.ReservationResponse;
import com.example.library.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "http://localhost:3000")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    // Get all reservations (LIBRARIAN only)
    @GetMapping
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        try {
            List<ReservationResponse> reservations = reservationService.findAll();
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get reservation by ID
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        try {
            ReservationResponse reservation = reservationService.findById(id);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Get current user's reservations
    @GetMapping("/my-reservations")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(Authentication authentication) {
        try {
            String userEmail = authentication.getName(); // Email from JWT
            
            // Get user ID from email (you might want to add this to UserService)
            // For now, we'll use a workaround
            List<ReservationResponse> reservations = reservationService.findAll().stream()
                    .filter(r -> r.getUserEmail().equals(userEmail))
                    .toList();
            
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get current user's active reservations
    @GetMapping("/my-reservations/active")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ReservationResponse>> getMyActiveReservations(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            
            List<ReservationResponse> reservations = reservationService.findAll().stream()
                    .filter(r -> r.getUserEmail().equals(userEmail) && 
                                r.getStatus().toString().equals("ACTIVE"))
                    .toList();
            
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Create new reservation (USER creates their own reservation)
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createReservation(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName(); // Get email from JWT token
            ReservationResponse reservation = reservationService.createReservation(userEmail, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create reservation");
        }
    }

    // Return a book (Mark reservation as RETURNED)
    @PatchMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('USER', 'LIBRARIAN')")
    public ResponseEntity<?> returnBook(@PathVariable Long id) {
        try {
            ReservationResponse reservation = reservationService.returnBook(id);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete reservation (LIBRARIAN only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        try {
            reservationService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Get reservations by book ID (LIBRARIAN only)
    @GetMapping("/book/{bookId}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ResponseEntity<List<ReservationResponse>> getReservationsByBook(@PathVariable Long bookId) {
        try {
            List<ReservationResponse> reservations = reservationService.findByBookId(bookId);
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}