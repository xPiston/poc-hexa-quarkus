package fr.dllv.booking.ui.http;

import fr.dllv.booking.infrastructure.persistence.jpa.entity.ApiTokenRecord;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.UserRecord;
import fr.dllv.booking.infrastructure.security.AuthenticatedUser;
import fr.dllv.booking.ui.http.dto.ErrorResponse;
import fr.dllv.booking.ui.http.dto.LoginRequest;
import fr.dllv.booking.ui.http.dto.LoginResponse;
import fr.dllv.booking.ui.http.dto.UserDto;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.security.SecureRandom;

/**
 * Adapter entrant d'AUTHENTIFICATION (jetons Bearer). Hors coeur metier :
 * le domaine ne connait que des AttendeeId opaques.
 */
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    EntityManager em;

    @Inject
    SecurityIdentity identity;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response login(LoginRequest request) {
        String email = request == null || request.email() == null ? "" : request.email();
        String password = request == null || request.password() == null ? "" : request.password();

        UserRecord user = em.createQuery("select u from UserRecord u where u.email = :email", UserRecord.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);

        if (user == null || !BcryptUtil.matches(password, user.password)) {
            return Response.status(422)
                    .entity(new ErrorResponse("InvalidCredentials", "Identifiants invalides."))
                    .build();
        }

        String token = generateToken();
        em.persist(new ApiTokenRecord(user, token));

        return Response.ok(new LoginResponse(token, toDto(user))).build();
    }

    @GET
    @Path("/me")
    @Authenticated
    public Response me() {
        AuthenticatedUser user = (AuthenticatedUser) identity.getPrincipal();

        return Response.ok(new LoginResponseUserOnly(toDto(user))).build();
    }

    @POST
    @Path("/logout")
    @Authenticated
    @Transactional
    public Response logout(@HeaderParam("Authorization") String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring("Bearer ".length());
            ApiTokenRecord apiToken = em.find(ApiTokenRecord.class, token);
            if (apiToken != null) {
                em.remove(apiToken);
            }
        }

        return Response.noContent().build();
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        StringBuilder hex = new StringBuilder(64);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    private UserDto toDto(UserRecord user) {
        return new UserDto(user.id, user.name, user.email, user.attendeeId);
    }

    private UserDto toDto(AuthenticatedUser user) {
        return new UserDto(user.id(), user.name(), user.email(), user.attendeeId());
    }

    private record LoginResponseUserOnly(UserDto user) {
    }
}
