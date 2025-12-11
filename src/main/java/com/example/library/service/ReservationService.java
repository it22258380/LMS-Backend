package com.example.library.service;

import com.example.library.DTO.ReservationRequest;
import com.example.library.DTO.ReservationResponse;
import com.example.library.entity.Book;
import com.example.library.entity.Reservation;
import com.example.library.entity.User;
import com.example.library.enums.BookStatus;
import com.example.library.enums.ReservationStatus;
import com.example.library.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    // Get all reservations
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get reservation by ID
    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));
        return convertToResponse(reservation);
    }

    // Get user's reservations
    public List<ReservationResponse> findByUserId(Long userId) {
        return reservationRepository.findByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get user's active reservations
    public List<ReservationResponse> findActiveReservationsByUserId(Long userId) {
        return reservationRepository.findByUserIdAndStatus(userId, ReservationStatus.ACTIVE).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get reservations for a book
    public List<ReservationResponse> findByBookId(Long bookId) {
        return reservationRepository.findByBookId(bookId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Create new reservation (with validation)
    @Transactional
    public ReservationResponse createReservation(String userEmail, ReservationRequest request) {
        // Validate duration
        if (request.getDurationDays() != 7 && 
            request.getDurationDays() != 14 && 
            request.getDurationDays() != 21) {
            throw new RuntimeException("Duration must be 7, 14, or 21 days");
        }

        // Get user by email
        User user = userService.findByEmail(userEmail);

        // Check if user is blacklisted
        if (user.getIsBlacklisted()) {
            throw new RuntimeException("User is blacklisted and cannot reserve books");
        }

        // Get book
        Book book = bookService.findBookById(request.getBookId());

        // Check if book is available
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new RuntimeException("Book is not available for reservation");
        }

        // Check if book already has an active reservation
        if (reservationRepository.existsByBookIdAndStatus(request.getBookId(), ReservationStatus.ACTIVE)) {
            throw new RuntimeException("Book is already reserved");
        }

        // Create reservation
        Reservation reservation = new Reservation(user, book, request.getDurationDays());
        reservation = reservationRepository.save(reservation);

        // Update book status to RESERVED
        bookService.updateBookStatus(request.getBookId(), BookStatus.RESERVED);

        return convertToResponse(reservation);
    }

    // Return a book (mark reservation as RETURNED)
    @Transactional
    public ReservationResponse returnBook(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + reservationId));

        if (reservation.getStatus() == ReservationStatus.RETURNED) {
            throw new RuntimeException("Book has already been returned");
        }

        // Update reservation status
        reservation.setStatus(ReservationStatus.RETURNED);
        reservation = reservationRepository.save(reservation);

        // Update book status to AVAILABLE
        Book book = reservation.getBook();
        bookService.updateBookStatus(book.getId(), BookStatus.AVAILABLE);

        return convertToResponse(reservation);
    }

    // Delete reservation (admin only)
    @Transactional
    public void deleteById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        // If reservation is active, make book available
        if (reservation.getStatus() == ReservationStatus.ACTIVE) {
            Book book = reservation.getBook();
            bookService.updateBookStatus(book.getId(), BookStatus.AVAILABLE);
        }

        reservationRepository.deleteById(id);
    }

    // Helper method to convert entity to response DTO
    private ReservationResponse convertToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setUserId(reservation.getUser().getId());
        response.setUserEmail(reservation.getUser().getEmail());
        response.setBookId(reservation.getBook().getId());
        response.setBookTitle(reservation.getBook().getTitle());
        response.setBookAuthor(reservation.getBook().getAuthor());
        response.setReservationDate(reservation.getReservationDate());
        response.setDueDate(reservation.getDueDate());
        response.setStatus(reservation.getStatus());
        return response;
    }
}