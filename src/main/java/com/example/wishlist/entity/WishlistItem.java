package com.example.wishlist.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "wishlist_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WishlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,updatable = false)
    private User user;

    @Column(nullable = false, updatable = false, columnDefinition = "TEXT")
    @Pattern(regexp = "^https://.+")
    private String url;

    @Setter
    @Column(length = 500)
    private String title;

    @Setter
    @Positive
    @Column(precision = 20, scale = 8)
    private BigDecimal currentPrice;

    @Setter
    @Positive
    @Column(precision = 20, scale = 8)
    private BigDecimal targetPrice;

    @Setter
    @Column(length = 3)
    @Pattern(regexp = "^[A-Z]{3}$")
    private String currency;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ItemStatus status = ItemStatus.ACTIVE;

    @Setter
    private Instant lastCheckedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Setter
    @Column(nullable = false)
    private boolean notifyOnAnyDrop = false;

    public WishlistItem(User user, String url) {
        this.user = user;
        this.url = url;
    }
}
