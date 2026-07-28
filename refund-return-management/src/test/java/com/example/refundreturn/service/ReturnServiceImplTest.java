package com.example.refundreturn.service;

import com.example.refundreturn.config.ReturnPolicyProperties;
import com.example.refundreturn.dto.InitiateRefundDto;
import com.example.refundreturn.dto.ReturnResponseDto;
import com.example.refundreturn.entity.*;
import com.example.refundreturn.enums.ItemCondition;
import com.example.refundreturn.enums.RefundMethod;
import com.example.refundreturn.enums.ReturnStatus;
import com.example.refundreturn.exception.ItemNotReceivedException;
import com.example.refundreturn.mapper.ReturnMapper;
import com.example.refundreturn.repository.OrderItemRepository;
import com.example.refundreturn.repository.OrderRepository;
import com.example.refundreturn.repository.ReturnRequestRepository;
import com.example.refundreturn.service.impl.ReturnServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Covers the two trickiest pieces of business logic:
 *  1. Refund amount / restocking-fee calculation.
 *  2. The "item must be received before refund" rule and its exemption
 *     for no-return-needed items (e.g. digital goods).
 */
class ReturnServiceImplTest {

    @Mock private ReturnRequestRepository returnRequestRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;

    private ReturnServiceImpl returnService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReturnPolicyProperties policy = new ReturnPolicyProperties();
        policy.setWindowDays(30);
        policy.setDamagedRestockingFeeRate(new BigDecimal("0.15"));

        returnService = new ReturnServiceImpl(
                returnRequestRepository,
                orderRepository,
                orderItemRepository,
                new ReturnStateMachine(),
                new ReturnMapper(),
                policy
        );

        // save() just echoes back what it's given, like a real repository would.
        when(returnRequestRepository.save(any(ReturnRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void refundAmountDeductsRestockingFeeOnlyForDamagedItems() {
        Order order = order();
        OrderItem unopenedItem = orderItem(order, "Headphones", "50.00", 2);
        OrderItem damagedItem = orderItem(order, "Speaker", "100.00", 1);

        ReturnRequest returnRequest = ReturnRequest.builder()
                .id(1L)
                .order(order)
                .status(ReturnStatus.ITEM_RECEIVED) // already received, so refund can be initiated
                .build();

        returnRequest.getItems().add(
                ReturnItem.builder().returnRequest(returnRequest).orderItem(unopenedItem)
                        .quantity(2).condition(ItemCondition.UNOPENED).build());
        returnRequest.getItems().add(
                ReturnItem.builder().returnRequest(returnRequest).orderItem(damagedItem)
                        .quantity(1).condition(ItemCondition.DAMAGED).build());

        when(returnRequestRepository.findById(1L)).thenReturn(Optional.of(returnRequest));

        ReturnResponseDto result = returnService.initiateRefund(1L, new InitiateRefundDto(RefundMethod.ORIGINAL_PAYMENT));

        // Subtotal: (2 * 50.00) + (1 * 100.00) = 200.00
        // Restocking fee: only the damaged speaker, 15% of 100.00 = 15.00
        // Expected refund: 200.00 - 15.00 = 185.00
        assertEquals(0, new BigDecimal("15.00").compareTo(result.refund().restockingFee()));
        assertEquals(0, new BigDecimal("185.00").compareTo(result.refund().amount()));
        assertEquals(ReturnStatus.REFUND_INITIATED, result.status());
    }

    @Test
    void refundCannotBeInitiatedBeforeItemIsReceived() {
        Order order = order();
        OrderItem item = orderItem(order, "Widget", "20.00", 1);

        ReturnRequest returnRequest = ReturnRequest.builder()
                .id(2L)
                .order(order)
                .status(ReturnStatus.APPROVED) // not yet ITEM_RECEIVED
                .build();
        returnRequest.getItems().add(
                ReturnItem.builder().returnRequest(returnRequest).orderItem(item)
                        .quantity(1).condition(ItemCondition.UNOPENED).build());

        when(returnRequestRepository.findById(2L)).thenReturn(Optional.of(returnRequest));

        assertThrows(ItemNotReceivedException.class,
                () -> returnService.initiateRefund(2L, new InitiateRefundDto(RefundMethod.STORE_CREDIT)));
    }

    @Test
    void noReturnNeededItemsSkipTheReceivedCheck() {
        Order order = order();
        OrderItem digitalItem = orderItem(order, "E-book", "10.00", 1);

        ReturnRequest returnRequest = ReturnRequest.builder()
                .id(3L)
                .order(order)
                .status(ReturnStatus.APPROVED) // never goes through ITEM_RECEIVED
                .build();
        returnRequest.getItems().add(
                ReturnItem.builder().returnRequest(returnRequest).orderItem(digitalItem)
                        .quantity(1).condition(ItemCondition.UNOPENED).noReturnNeeded(true).build());

        when(returnRequestRepository.findById(3L)).thenReturn(Optional.of(returnRequest));

        ReturnResponseDto result = returnService.initiateRefund(3L, new InitiateRefundDto(RefundMethod.STORE_CREDIT));

        assertEquals(0, new BigDecimal("10.00").compareTo(result.refund().amount()));
    }

    // ---- fixtures -----------------------------------------------------------

    private Order order() {
        return Order.builder().id(100L).customerId(1L).items(List.of()).build();
    }

    private OrderItem orderItem(Order order, String name, String price, int quantity) {
        return OrderItem.builder()
                .id((long) name.hashCode())
                .order(order)
                .productId(1L)
                .productName(name)
                .quantity(quantity)
                .unitPrice(new BigDecimal(price))
                .build();
    }
}
