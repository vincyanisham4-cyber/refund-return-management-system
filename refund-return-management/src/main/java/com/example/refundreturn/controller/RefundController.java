package com.example.refundreturn.controller;

import com.example.refundreturn.dto.RefundResponseDto;
import com.example.refundreturn.service.RefundService;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/refunds")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @GetMapping("/{id}")
    public RefundResponseDto get(@PathVariable Long id) {
        return refundService.getRefund(id);
    }
}