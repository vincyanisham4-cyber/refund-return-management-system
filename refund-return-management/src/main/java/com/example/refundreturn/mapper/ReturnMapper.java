package com.example.refundreturn.mapper;

import com.example.refundreturn.dto.*;
import com.example.refundreturn.entity.Refund;
import com.example.refundreturn.entity.ReturnItem;
import com.example.refundreturn.entity.ReturnRequest;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Manual entity <-> DTO mapper. A hand-written mapper is used here
 * (instead of MapStruct) to keep the example dependency-light and easy
 * to read; swap in MapStruct if you prefer generated mappers at scale.
 */
@Component
public class ReturnMapper {

    public ReturnResponseDto toReturnResponse(ReturnRequest r) {
        List<ReturnItemResponseDto> items = r.getItems().stream()
                .map(this::toReturnItemResponse)
                .toList();

        RefundResponseDto refundDto = r.getRefund() != null ? toRefundResponse(r.getRefund()) : null;

        return new ReturnResponseDto(
                r.getId(),
                r.getOrder().getId(),
                r.getOrder().getCustomerId(),
                items,
                r.getReason(),
                r.getRejectionReason(),
                r.getStatus(),
                r.getRequestedDate(),
                r.getResolvedDate(),
                refundDto
        );
    }

    public ReturnItemResponseDto toReturnItemResponse(ReturnItem item) {
        return new ReturnItemResponseDto(
                item.getId(),
                item.getOrderItem().getId(),
                item.getOrderItem().getProductName(),
                item.getQuantity(),
                item.getCondition(),
                item.getOrderItem().getUnitPrice()
        );
    }

    public RefundResponseDto toRefundResponse(Refund refund) {
        return new RefundResponseDto(
                refund.getId(),
                refund.getReturnRequest().getId(),
                refund.getAmount(),
                refund.getRestockingFee(),
                refund.getMethod(),
                refund.getStatus(),
                refund.getProcessedDate()
        );
    }
}
