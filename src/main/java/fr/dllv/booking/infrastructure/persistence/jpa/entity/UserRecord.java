package fr.dllv.booking.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Utilisateur applicatif (concern SECURITE, couche infrastructure).
 *
 * Il porte un `attendeeId` UUID stable, expose au domaine comme AttendeeId :
 * le coeur metier ne connait jamais un "utilisateur" au sens securite,
 * seulement un identifiant opaque. Decouple de la notion de securite du
 * framework web.
 */
@Entity
@Table(name = "users")
public class UserRecord {

    @Id
    @Column(length = 36)
    public String id;

    @Column(name = "attendee_id", length = 36, nullable = false, unique = true)
    public String attendeeId;

    @Column(length = 180, nullable = false, unique = true)
    public String email;

    @Column(length = 255, nullable = false)
    public String name;

    @Column(length = 255, nullable = false)
    public String password;
}
