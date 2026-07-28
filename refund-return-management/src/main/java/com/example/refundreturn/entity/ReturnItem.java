package com.example.refundreturn.entity;

import com.example.refundreturn.enums.ItemCondition;
import jakarta.persistence.*;
import lombok.*;

/**
 * A single line within a {@link ReturnRequest} — references the
 * original {@link OrderItem} being returned, how many units, and the
 * reported condition (used to decide restocking fees, etc.).
 */
@Entity
@Table(name = "return_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "return_request_id", nullable = false)
    private ReturnRequest returnRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem orderItem;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemCondition condition;

    /** True if the item is exempt from "must be received before refund" (e.g. digital goods). */
    @Builder.Default
    private boolean noReturnNeeded = false;
}
