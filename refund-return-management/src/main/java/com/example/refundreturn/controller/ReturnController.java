package com.example.refundreturn.controller;

import com.example.refundreturn.dto.*;
import com.example.refundreturn.enums.ReturnStatus;
import com.example.refundreturn.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/returns")

public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping
    public ResponseEntity<ReturnResponseDto> create(@Valid @RequestBody CreateReturnRequestDto dto) {
        ReturnResponseDto created = returnService.createReturnRequest(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ReturnResponseDto get(@PathVariable Long id) {
        return returnService.getReturnRequest(id);
    }

    @GetMapping
    public List<ReturnResponseDto> list(@RequestParam(required = false) Long customerId,
                                         @RequestParam(required = false) ReturnStatus status) {
        return returnService.search(customerId, status);
    }

    @PatchMapping("/{id}/approve")
    public ReturnResponseDto approve(@PathVariable Long id) {
        return returnService.approve(id);
    }

    @PatchMapping("/{id}/reject")
    public ReturnResponseDto reject(@PathVariable Long id, @Valid @RequestBody RejectReturnDto dto) {
        return returnService.reject(id, dto.rejectionReason());
    }

    @PatchMapping("/{id}/mark-received")
    public ReturnResponseDto markReceived(@PathVariable Long id) {
        return returnService.markItemReceived(id);
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<ReturnResponseDto> initiateRefund(@PathVariable Long id,
                                                              @Valid @RequestBody InitiateRefundDto dto) {
        ReturnResponseDto result = returnService.initiateRefund(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
}
