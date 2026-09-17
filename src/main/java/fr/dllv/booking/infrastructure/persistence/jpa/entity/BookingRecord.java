package fr.dllv.booking.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Modele de persistance JPA (detail d'INFRASTRUCTURE).
 *
 * Equivalent du BookingRecord Doctrine de la version Symfony. Il ne quitte
 * JAMAIS cette couche : BookingMapper le traduit vers l'agregat de domaine
 * Booking et inversement. Le domaine ignore son existence.
 */
@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_bookings_resource_slot", columnList = "resource_id, starts_at, ends_at"),
        @Index(name = "idx_bookings_status_requested", columnList = "status, requested_at"),
        @Index(name = "idx_bookings_attendee", columnList = "attendee_id")
})
public class BookingRecord {

    @Id
    @Column(length = 36)
    public String id;

    @Column(name = "resource_id", length = 36, nullable = false)
    public String resourceId;

    @Column(name = "attendee_id", length = 36, nullable = false)
    public String attendeeId;

    @Column(name = "starts_at", nullable = false)
    public OffsetDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    public OffsetDateTime endsAt;

    @Column(length = 40, nullable = false)
    public String status;

    @Column(nullable = false)
    public boolean waitlisted;

    @Column(name = "requested_at", nullable = false)
    public OffsetDateTime requestedAt;
}
