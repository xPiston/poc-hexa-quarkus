package fr.dllv.booking.ui.http;

import fr.dllv.booking.infrastructure.persistence.jpa.entity.ApiTokenRecord;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.ResourceRecord;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.UserRecord;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Tests de CONTRAT de l'API REST (adapter entrant HTTP), version Quarkus.
 * Memes comportements que la version Symfony : auth par jeton, validation,
 * traduction des exceptions metier en codes HTTP, format de sortie.
 *
 * Les donnees (utilisateurs, ressources) sont creees dans des transactions
 * COMMISES a part (QuarkusTransaction.requiringNew) : la requete HTTP tourne
 * dans un autre thread/une autre connexion que le test, elle ne verrait pas
 * des changements restes dans une transaction de test non commise.
 */
@QuarkusTest
class BookingApiTest {

    @Inject
    EntityManager em;

    private record TestUser(String email, String token) {
    }

    private TestUser makeUser() {
        String email = UUID.randomUUID() + "@booking.test";
        String token = randomToken();

        QuarkusTransaction.requiringNew().run(() -> {
            UserRecord user = new UserRecord();
            user.id = UUID.randomUUID().toString();
            user.attendeeId = UUID.randomUUID().toString();
            user.email = email;
            user.name = "Test User";
            user.password = BcryptUtil.bcryptHash("password");
            em.persist(user);
            em.persist(new ApiTokenRecord(user, token));
        });

        return new TestUser(email, token);
    }

    private String seedResource(int capacity) {
        String id = UUID.randomUUID().toString();

        QuarkusTransaction.requiringNew().run(() -> {
            ResourceRecord record = new ResourceRecord();
            record.id = id;
            record.name = "Salle " + id.substring(0, 6);
            record.capacity = capacity;
            em.persist(record);
        });

        return id;
    }

    private Map<String, Object> futureSlot(int inDays, int startHour, int durationHours) {
        OffsetDateTime start = OffsetDateTime.now().withHour(startHour).withMinute(0).withSecond(0).withNano(0)
                .plusDays(inDays);
        return Map.of(
                "starts_at", start.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                "ends_at", start.plusHours(durationHours).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
    }

    private Map<String, Object> futureSlot() {
        return futureSlot(2, 10, 1);
    }

    private String randomToken() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    @Test
    void refuse_la_creation_sans_authentification() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of())
                .when().post("/api/bookings")
                .then().statusCode(401);
    }

    @Test
    void expose_la_liste_des_ressources_publique() {
        seedResource(1);

        given()
                .when().get("/api/resources")
                .then().statusCode(200)
                .body("data", notNullValue());
    }

    @Test
    void emet_un_jeton_via_login() {
        TestUser user = makeUser();

        given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", user.email(), "password", "password"))
                .when().post("/api/login")
                .then().statusCode(200)
                .body("token", notNullValue())
                .body("user.email", equalTo(user.email()));
    }

    @Test
    void cree_une_reservation_en_attente() {
        TestUser user = makeUser();
        String resource = seedResource(1);
        Map<String, Object> slot = futureSlot();

        var body = new java.util.HashMap<>(slot);
        body.put("resource_id", resource);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(body)
                .when().post("/api/bookings")
                .then().statusCode(201)
                .body("data.status", equalTo("EN_ATTENTE"))
                .body("data.waitlisted", equalTo(false));
    }

    @Test
    void confirme_une_reservation_existante() {
        TestUser user = makeUser();
        String resource = seedResource(1);
        var body = new java.util.HashMap<>(futureSlot());
        body.put("resource_id", resource);

        String bookingId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(body)
                .when().post("/api/bookings")
                .then().statusCode(201)
                .extract().path("data.id");

        given()
                .header("Authorization", "Bearer " + user.token())
                .when().post("/api/bookings/{id}/confirm", bookingId)
                .then().statusCode(200)
                .body("data.status", equalTo("CONFIRMEE"));
    }

    @Test
    void renvoie_409_quand_la_ressource_est_complete_sans_liste_d_attente() {
        TestUser user = makeUser();
        String resource = seedResource(1);
        var body = new java.util.HashMap<>(futureSlot());
        body.put("resource_id", resource);

        String firstId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(body)
                .when().post("/api/bookings")
                .then().extract().path("data.id");

        given().header("Authorization", "Bearer " + user.token())
                .when().post("/api/bookings/{id}/confirm", firstId);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(body)
                .when().post("/api/bookings")
                .then().statusCode(409)
                .body("error", equalTo("OverlappingBookingException"));
    }

    @Test
    void propose_la_liste_d_attente_avec_l_opt_in() {
        TestUser user = makeUser();
        String resource = seedResource(1);
        var body = new java.util.HashMap<>(futureSlot());
        body.put("resource_id", resource);

        String firstId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(body)
                .when().post("/api/bookings")
                .then().extract().path("data.id");

        given().header("Authorization", "Bearer " + user.token())
                .when().post("/api/bookings/{id}/confirm", firstId);

        var waitlistBody = new java.util.HashMap<>(body);
        waitlistBody.put("join_waitlist", true);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(waitlistBody)
                .when().post("/api/bookings")
                .then().statusCode(201)
                .body("data.waitlisted", equalTo(true));
    }

    @Test
    void annule_et_promeut_automatiquement_la_liste_d_attente() {
        TestUser alice = makeUser();
        TestUser bob = makeUser();
        String resource = seedResource(1);
        var body = new java.util.HashMap<>(futureSlot());
        body.put("resource_id", resource);

        String aliceBookingId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + alice.token())
                .body(body)
                .when().post("/api/bookings")
                .then().extract().path("data.id");

        given().header("Authorization", "Bearer " + alice.token())
                .when().post("/api/bookings/{id}/confirm", aliceBookingId);

        var waitlistBody = new java.util.HashMap<>(body);
        waitlistBody.put("join_waitlist", true);

        String bobBookingId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + bob.token())
                .body(waitlistBody)
                .when().post("/api/bookings")
                .then().extract().path("data.id");

        given()
                .header("Authorization", "Bearer " + alice.token())
                .when().post("/api/bookings/{id}/cancel", aliceBookingId)
                .then().statusCode(200)
                .body("status", equalTo("ANNULEE"))
                .body("penalty_applied", equalTo(false))
                .body("promoted_booking_id", equalTo(bobBookingId));
    }

    @Test
    void valide_techniquement_la_requete() {
        TestUser user = makeUser();

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(Map.of())
                .when().post("/api/bookings")
                .then().statusCode(422)
                .body("error", equalTo("ValidationError"));
    }

    @Test
    void traduit_une_regle_metier_violee_en_422_creneau_dans_le_passe() {
        TestUser user = makeUser();
        String resource = seedResource(1);
        OffsetDateTime start = OffsetDateTime.now().minusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(Map.of(
                        "resource_id", resource,
                        "starts_at", start.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                        "ends_at", start.plusHours(1).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)))
                .when().post("/api/bookings")
                .then().statusCode(422)
                .body("error", equalTo("BookingInThePastException"));
    }

    @Test
    void liste_les_reservations_du_participant_authentifie() {
        TestUser user = makeUser();
        String resource = seedResource(1);
        var body = new java.util.HashMap<>(futureSlot());
        body.put("resource_id", resource);

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + user.token())
                .body(body)
                .when().post("/api/bookings");

        given()
                .header("Authorization", "Bearer " + user.token())
                .when().get("/api/bookings")
                .then().statusCode(200)
                .body("data", hasSize(1));
    }
}
