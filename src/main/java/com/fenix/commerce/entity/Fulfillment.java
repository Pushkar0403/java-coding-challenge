package com.fenix.commerce.entity;

import com.fenix.commerce.entity.enums.FulfillmentStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "fulfillments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"organization_id", "order_id", "external_fulfillment_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Fulfillment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "external_fulfillment_id", nullable = false, length = 128)
    private String externalFulfillmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private FulfillmentStatus status = FulfillmentStatus.UNKNOWN;

    @Column(name = "carrier", length = 64)
    private String carrier;

    @Column(name = "service_level", length = 64)
    private String serviceLevel;

    @Column(name = "ship_from_location")
    private String shipFromLocation;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @OneToMany(mappedBy = "fulfillment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Tracking> trackings = new ArrayList<>();

    public UUID getOrderId() {
        return order != null ? order.getId() : null;
    }
}
