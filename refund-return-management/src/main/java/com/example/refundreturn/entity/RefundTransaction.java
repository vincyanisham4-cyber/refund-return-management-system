package com.example.refundreturn.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Optional audit-trail row: one per attempt to actually move money
 * through a payment gateway for a given {@link Refund}. Keeping this
 * separate from Refund lets you retry failed attempts without losing
 * history.
 */
@Entity
@Table(name = "refund_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "refund_id", nullable = false)
    private Refund refund;

    /** Raw response/reference id from the payment gateway. Store as text for flexibility. */
    @Column(length = 2000)
    private String gatewayResponse;

    private boolean success;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
