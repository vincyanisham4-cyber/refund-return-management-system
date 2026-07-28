package com.example.refundreturn.service.impl;

import com.example.refundreturn.config.ReturnPolicyProperties;
import com.example.refundreturn.dto.*;
import com.example.refundreturn.entity.*;
import com.example.refundreturn.enums.ItemCondition;
import com.example.refundreturn.enums.RefundStatus;
import com.example.refundreturn.enums.ReturnStatus;
import com.example.refundreturn.exception.*;
import com.example.refundreturn.mapper.ReturnMapper;
import com.example.refundreturn.repository.OrderItemRepository;
import com.example.refundreturn.repository.OrderRepository;
import com.example.refundreturn.repository.ReturnRequestRepository;
import com.example.refundreturn.service.ReturnService;
import com.example.refundreturn.service.ReturnStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Core business logic for the return lifecycle. Kept as a single
 * service (rather than splitting into many collaborators) since the
 * workflow is small enough that extra layers would just add
 * indirection — see CONSTRAINTS in the original spec ("no unnecessary
 * abstraction layers").
 */
@Service
public class ReturnServiceImpl implements ReturnService {

    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ReturnStateMachine stateMachine;
    private final ReturnMapper mapper;
    private final ReturnPolicyProperties policy;

    public ReturnServiceImpl(ReturnRequestRepository returnRequestRepository,
                              OrderRepository orderRepository,
                              OrderItemRepository orderItemRepository,
                              ReturnStateMachine stateMachine,
                              ReturnMapper mapper,
                              ReturnPolicyProperties policy) {
        this.returnRequestRepository = returnRequestRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.stateMachine = stateMachine;
        this.mapper = mapper;
        this.policy = policy;
    }

    @Override
    @Transactional
    public ReturnResponseDto createReturnRequest(CreateReturnRequestDto dto) {
        Order order = orderRepository.findById(dto.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + dto.orderId()));

        assertWithinReturnWindow(order);

        ReturnRequest returnRequest = ReturnRequest.builder()
                .order(order)
                .reason(dto.reason())
                .status(ReturnStatus.REQUESTED)
                .requestedDate(LocalDateTime.now())
                .build();

        for (ReturnItemRequestDto itemDto : dto.items()) {
            OrderItem orderItem = orderItemRepository.findById(itemDto.orderItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order item not found: " + itemDto.orderItemId()));

            assertNoActiveReturnFor(itemDto.orderItemId());
            assertQuantityWithinPurchased(orderItem, itemDto.quantity());

            ReturnItem returnItem = ReturnItem.builder()
                    .returnRequest(returnRequest)
                    .orderItem(orderItem)
                    .quantity(itemDto.quantity())
                    .condition(itemDto.condition())
                    .build();
            returnRequest.getItems().add(returnItem);
        }

        ReturnRequest saved = returnRequestRepository.save(returnRequest);
        return mapper.toReturnResponse(saved);
    }

    @Override
    public ReturnResponseDto getReturnRequest(Long id) {
        return mapper.toReturnResponse(getOrThrow(id));
    }

    @Override
    public List<ReturnResponseDto> search(Long customerId, ReturnStatus status) {
        return returnRequestRepository.search(customerId, status).stream()
                .map(mapper::toReturnResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReturnResponseDto approve(Long id) {
        ReturnRequest r = getOrThrow(id);
        // First transition REQUESTED -> UNDER_REVIEW automatically if still fresh, then -> APPROVED.
        moveTo(r, ReturnStatus.UNDER_REVIEW, r.getStatus() == ReturnStatus.REQUESTED);
        moveTo(r, ReturnStatus.APPROVED, true);
        return mapper.toReturnResponse(returnRequestRepository.save(r));
    }

    @Override
    @Transactional
    public ReturnResponseDto reject(Long id, String rejectionReason) {
        ReturnRequest r = getOrThrow(id);
        moveTo(r, ReturnStatus.UNDER_REVIEW, r.getStatus() == ReturnStatus.REQUESTED);
        moveTo(r, ReturnStatus.REJECTED, true);
        r.setRejectionReason(rejectionReason);
        r.setResolvedDate(LocalDateTime.now());
        return mapper.toReturnResponse(returnRequestRepository.save(r));
    }

    @Override
    @Transactional
    public ReturnResponseDto markItemReceived(Long id) {
        ReturnRequest r = getOrThrow(id);
        moveTo(r, ReturnStatus.ITEM_RECEIVED, true);
        return mapper.toReturnResponse(returnRequestRepository.save(r));
    }

    @Override
    @Transactional
    public ReturnResponseDto initiateRefund(Long id, InitiateRefundDto dto) {
        ReturnRequest r = getOrThrow(id);

        boolean allExempt = r.getItems().stream().allMatch(ReturnItem::isNoReturnNeeded);
        if (!allExempt) {
            // Items must be physically received before a refund can be initiated,
            // unless every item in the request is exempt (e.g. digital goods).
            if (r.getStatus() != ReturnStatus.ITEM_RECEIVED) {
                throw new ItemNotReceivedException(
                        "Cannot initiate refund: items have not been marked received for return " + id);
            }
        }

        stateMachine.assertTransitionAllowed(r.getStatus(), ReturnStatus.REFUND_INITIATED);
        r.setStatus(ReturnStatus.REFUND_INITIATED);

        BigDecimal restockingFee = calculateRestockingFee(r);
        BigDecimal amount = calculateRefundAmount(r).subtract(restockingFee);

        Refund refund = Refund.builder()
                .returnRequest(r)
                .amount(amount)
                .restockingFee(restockingFee)
                .method(dto.method())
                .status(RefundStatus.PENDING)
                .build();

        r.setRefund(refund);
        return mapper.toReturnResponse(returnRequestRepository.save(r));
    }

    // ---- business-rule helpers ---------------------------------------------------

    private void assertWithinReturnWindow(Order order) {
        if (order.getDeliveredDate() == null) {
            throw new ReturnWindowExpiredException("Order " + order.getId() + " has not been delivered yet");
        }
        LocalDateTime windowEnd = order.getDeliveredDate().plusDays(policy.getWindowDays());
        if (LocalDateTime.now().isAfter(windowEnd)) {
            throw new ReturnWindowExpiredException(
                    "Return window (" + policy.getWindowDays() + " days) has expired for order " + order.getId());
        }
    }

    private void assertNoActiveReturnFor(Long orderItemId) {
        List<ReturnItem> active = returnRequestRepository.findActiveReturnItemsForOrderItem(orderItemId);
        if (!active.isEmpty()) {
            throw new DuplicateReturnRequestException(
                    "An active return request already exists for order item " + orderItemId);
        }
    }

    private void assertQuantityWithinPurchased(OrderItem orderItem, int requestedQty) {
        if (requestedQty > orderItem.getQuantity()) {
            throw new IllegalArgumentException(
                    "Requested return quantity (" + requestedQty + ") exceeds purchased quantity ("
                            + orderItem.getQuantity() + ") for order item " + orderItem.getId());
        }
    }

    /**
     * Refund amount = sum(unitPrice * quantity) across all return items,
     * before restocking fees. Kept separate from the fee calculation so
     * each piece of the formula is easy to unit test independently.
     */
    private BigDecimal calculateRefundAmount(ReturnRequest r) {
        return r.getItems().stream()
                .map(item -> item.getOrderItem().getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Only items reported as DAMAGED incur a restocking fee (configurable
     * rate). This is a simplification — real systems might vary the fee
     * by product category or reason code too.
     */
    private BigDecimal calculateRestockingFee(ReturnRequest r) {
        return r.getItems().stream()
                .filter(item -> item.getCondition() == ItemCondition.DAMAGED)
                .map(item -> item.getOrderItem().getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                        .multiply(policy.getDamagedRestockingFeeRate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void moveTo(ReturnRequest r, ReturnStatus target, boolean shouldMove) {
        if (!shouldMove) {
            return;
        }
        stateMachine.assertTransitionAllowed(r.getStatus(), target);
        r.setStatus(target);
    }

    private ReturnRequest getOrThrow(Long id) {
        return returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Return request not found: " + id));
    }
}
