package com.example.library.repository;

import com.example.library.entity.Reservation;
import com.example.library.entity.User;
import com.example.library.entity.Book;
import com.example.library.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // Find all reservations by user
    List<Reservation> findByUser(User user);
    
    // Find all reservations by user ID
    List<Reservation> findByUserId(Long userId);
    
    // Find all reservations by book
    List<Reservation> findByBook(Book book);
    
    // Find all reservations by book ID
    List<Reservation> findByBookId(Long bookId);
    
    // Find active reservation for a specific book
    Optional<Reservation> findByBookIdAndStatus(Long bookId, ReservationStatus status);
    
    // Find all active reservations by user
    List<Reservation> findByUserIdAndStatus(Long userId, ReservationStatus status);
    
    // Check if book has active reservation
    boolean existsByBookIdAndStatus(Long bookId, ReservationStatus status);
}