package com.example.booking_service.Controller;

import com.example.booking_service.Service.BookingService;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/razorpay")
public class RazorPayController {
    @Autowired
    BookingService bookingService;

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature
    ) {
        try {
            bookingService.handleRazorpayWebhook(payload, signature);
            return ResponseEntity.ok("ok");
        } catch (IllegalArgumentException | RazorpayException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
