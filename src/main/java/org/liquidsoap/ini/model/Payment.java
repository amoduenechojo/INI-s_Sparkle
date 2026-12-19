package org.liquidsoap.ini.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    // Our own reference — generated before contacting the gateway, so
    // we can always locate this payment even if the gateway call fails.
    // Format: ISP-ORD-{yyyyMMdd}-{6 hex chars}, e.g. ISP-ORD-20260920-8F42A1.
    @Column(nullable = false, unique = true, length = 100)
    private String paymentReference;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String provider = "STANBIC_IBTC";

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "NGN";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    // The gateway's own transaction identifier. Nullable+unique: null until
    // the gateway assigns one, but no two payments may ever share one once set —
    // that uniqueness constraint is a second line of defence against duplicate processing.
    @Column(name = "gateway_transaction_reference", unique = true, length = 150)
    private String gatewayTransactionReference;

    private Instant paidAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}