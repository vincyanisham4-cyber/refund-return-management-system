package com.example.refundreturn.service.impl;

import com.example.refundreturn.dto.RefundResponseDto;
import com.example.refundreturn.entity.Refund;
import com.example.refundreturn.entity.RefundTransaction;
import com.example.refundreturn.enums.RefundStatus;
import com.example.refundreturn.enums.ReturnStatus;
import com.example.refundreturn.exception.ResourceNotFoundException;
import com.example.refundreturn.mapper.ReturnMapper;
import com.example.refundreturn.repository.RefundRepository;
import com.example.refundreturn.service.RefundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RefundServiceImpl implements RefundService {

    private final RefundRepository refundRepository;
    private final ReturnMapper mapper;

    public RefundServiceImpl(RefundRepository refundRepository, ReturnMapper mapper) {
        this.refundRepository = refundRepository;
        this.mapper = mapper;
    }

    @Override
    public RefundResponseDto getRefund(Long id) {
        return mapper.toRefundResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public RefundResponseDto markCompleted(Long refundId, String gatewayResponse, boolean success) {
        Refund refund = getOrThrow(refundId);

        RefundTransaction tx = RefundTransaction.builder()
                .refund(refund)
                .gatewayResponse(gatewayResponse)
                .success(success)
                .timestamp(LocalDateTime.now())
                .build();
        refund.getTransactions().add(tx);

        if (success) {
            refund.setStatus(RefundStatus.COMPLETED);
            refund.setProcessedDate(LocalDateTime.now());
            refund.getReturnRequest().setStatus(ReturnStatus.REFUND_COMPLETED);
            refund.getReturnRequest().setResolvedDate(LocalDateTime.now());
        } else {
            refund.setStatus(RefundStatus.FAILED);
        }

        return mapper.toRefundResponse(refundRepository.save(refund));
    }

    private Refund getOrThrow(Long id) {
        return refundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found: " + id));
    }
}
