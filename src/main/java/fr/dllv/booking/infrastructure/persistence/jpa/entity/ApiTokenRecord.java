package fr.dllv.booking.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Jeton d'API (Bearer) associe a un utilisateur. Emis au login, valide par
 * ApiTokenAuthMechanism a chaque requete sous /api.
 */
@Entity
@Table(name = "api_tokens")
public class ApiTokenRecord {

    @Id
    @Column(length = 64)
    public String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public UserRecord user;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt;

    protected ApiTokenRecord() {
    }

    public ApiTokenRecord(UserRecord user, String token) {
        this.user = user;
        this.token = token;
        this.createdAt = OffsetDateTime.now();
    }
}
