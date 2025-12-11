package com.example.library.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

public class ReservationRequest {
    
    @NotNull(message = "Book ID is required")
    private Long bookId;
    
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    private Integer durationDays; // 7, 14, or 21 days
    
    // Constructors
    public ReservationRequest() {}
    
    public ReservationRequest(Long bookId, Integer durationDays) {
        this.bookId = bookId;
        this.durationDays = durationDays;
    }
    
    // Getters and Setters
    public Long getBookId() {
        return bookId;
    }
    
    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
    
    public Integer getDurationDays() {
        return durationDays;
    }
    
    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }
}