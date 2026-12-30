package com.restaurantbooking.reservation;

import com.restaurantbooking.table.DiningTable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

/** A booking of one table. Date and start time are in the restaurant's local time. */
@Entity
public class Reservation {

    public static final int DEFAULT_DURATION_MINUTES = 90;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Random, so nobody can guess it. The API shows this and never the id. */
    @Column(nullable = false, unique = true, updatable = false)
    private UUID code;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 254)
    private String customerEmail;

    /** Optional. */
    @Column(length = 30)
    private String customerPhone;

    @Column(nullable = false)
    private int partySize;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private int durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dining_table_id", nullable = false)
    private DiningTable diningTable;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /** Required by JPA. */
    protected Reservation() {
    }

    /** Creates a confirmed reservation with the default duration. */
    public Reservation(String customerName, String customerEmail, String customerPhone,
                       int partySize, LocalDate date, LocalTime startTime, DiningTable diningTable) {
        this.code = UUID.randomUUID();
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.partySize = partySize;
        this.date = date;
        this.startTime = startTime;
        this.durationMinutes = DEFAULT_DURATION_MINUTES;
        this.status = ReservationStatus.CONFIRMED;
        this.diningTable = diningTable;
    }

    public Long getId() {
        return id;
    }

    public UUID getCode() {
        return code;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public int getPartySize() {
        return partySize;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public DiningTable getDiningTable() {
        return diningTable;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime startsAt() {
        return date.atTime(startTime);
    }

    public LocalDateTime endsAt() {
        return startsAt().plusMinutes(durationMinutes);
    }

    public void cancel(){
        this.status=ReservationStatus.CANCELLED;
    }
}
