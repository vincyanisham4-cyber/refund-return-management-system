package com.example.refundreturn.entity;

import com.example.refundreturn.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ASSUMPTION: Order is assumed to already exist in the wider system
 * (owned by an Order/Checkout module). This is a minimal stub — just
 * enough fields to support the return/refund workflow. In a real system
 * you would NOT redefine this entity here; you'd reference the real one.
 *
 * Key assumption: {@code deliveredDate} is the anchor for the return
 * window (e.g. 30 days from delivery, not from order placement).
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    /** Anchor date for the return window calculation. Null until delivered. */
    private LocalDateTime deliveredDate;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
}
