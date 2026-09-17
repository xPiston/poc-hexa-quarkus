package fr.dllv.booking.infrastructure.security;

import fr.dllv.booking.infrastructure.persistence.jpa.entity.ApiTokenRecord;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.UserRecord;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.IdentityProvider;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.TokenAuthenticationRequest;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/**
 * Traduit un jeton Bearer en identite Quarkus (SecurityIdentity) pour le
 * mecanisme "access_token". Adapter de securite (infrastructure) : le domaine
 * n'en sait rien.
 *
 * L'authentification HTTP tourne par defaut sur la boucle d'evenements Vert.x
 * (non-bloquante) ; la lecture en base est bloquante, d'ou le passage par
 * `context.runBlocking()` qui bascule sur un thread ouvrier. Cette phase
 * d'authentification precede l'entree dans la ressource JAX-RS : aucun
 * contexte de requete CDI n'est encore actif, donc l'EntityManager exige une
 * transaction explicite (necessaire de toute facon pour charger l'association
 * LAZY `apiToken.user`).
 */
@ApplicationScoped
public final class ApiTokenIdentityProvider implements IdentityProvider<TokenAuthenticationRequest> {

    @Inject
    EntityManager em;

    @Override
    public Class<TokenAuthenticationRequest> getRequestType() {
        return TokenAuthenticationRequest.class;
    }

    @Override
    public Uni<SecurityIdentity> authenticate(TokenAuthenticationRequest request, AuthenticationRequestContext context) {
        return context.runBlocking(() -> QuarkusTransaction.call(() -> lookup(request)));
    }

    private SecurityIdentity lookup(TokenAuthenticationRequest request) {
        String token = request.getToken().getToken();
        ApiTokenRecord apiToken = em.find(ApiTokenRecord.class, token);

        if (apiToken == null) {
            return null;
        }

        UserRecord user = apiToken.user;
        AuthenticatedUser principal = new AuthenticatedUser(user.id, user.attendeeId, user.email, user.name);

        return QuarkusSecurityIdentity.builder()
                .setPrincipal(principal)
                .addRole("user")
                .addAttribute("user", principal)
                .build();
    }
}
