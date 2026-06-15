package com.example.booking_service.Exception;

public class SeatLockedException extends Exception {
    public SeatLockedException(String message){
        super(message);
    }
}
