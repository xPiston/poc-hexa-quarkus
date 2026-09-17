package fr.dllv.booking.infrastructure.fixtures;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.ResourceRecord;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.UserRecord;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Donnees de demo (equivalent des fixtures Doctrine / seeders Laravel). Les
 * reservations sont creees VIA LE DOMAINE (entites + repository), pas par
 * insertion brute ; ressources et utilisateurs, eux, sont des details
 * d'infrastructure inseres directement (comme cote PHP).
 *
 * Comptes de demo (mot de passe "password") : alice/bob/carol@booking.test
 *
 * Ne s'execute que si la table resources est vide, et seulement quand
 * `booking.bootstrap-db=true` (desactive sur le conteneur "scheduler" du
 * docker-compose, exactement comme BOOTSTRAP_DB=0 cote Symfony).
 */
@ApplicationScoped
public class DemoDataSeeder {

    @Inject
    EntityManager em;

    @Inject
    BookingRepository bookings;

    @ConfigProperty(name = "booking.bootstrap-db", defaultValue = "true")
    boolean bootstrapDb;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (!bootstrapDb) {
            return;
        }

        Long resourceCount = em.createQuery("select count(r) from ResourceRecord r", Long.class)
                .getSingleResult();
        if (resourceCount > 0) {
            return;
        }

        ResourceRecord everest = resource("Salle Everest", 1);
        ResourceRecord montBlanc = resource("Salle Mont-Blanc", 1);
        resource("Salle Kilimandjaro", 1);
        resource("Espace Coworking (open space)", 4);

        UserRecord alice = user("Alice Martin", "alice@booking.test");
        UserRecord bob = user("Bob Durand", "bob@booking.test");
        user("Carol Nguyen", "carol@booking.test");

        em.flush();

        ResourceId everestId = ResourceId.fromString(everest.id);
        ResourceId montBlancId = ResourceId.fromString(montBlanc.id);
        AttendeeId aliceId = AttendeeId.fromString(alice.attendeeId);
        AttendeeId bobId = AttendeeId.fromString(bob.attendeeId);

        OffsetDateTime today = OffsetDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        OffsetDateTime requestedAt = today.minusDays(2);

        for (int offset : new int[] { 1, 2, 3, 5 }) {
            OffsetDateTime day = today.plusDays(offset);
            confirmed(everestId, aliceId, day.withHour(9).withMinute(0), day.withHour(10).withMinute(30), requestedAt);
            confirmed(montBlancId, bobId, day.withHour(14).withMinute(0), day.withHour(15).withMinute(0), requestedAt);
        }

        // Scenario liste d'attente : Everest complet demain 11h-12h (Alice),
        // Bob en attente sur le meme creneau (demande recente pour ne pas expirer).
        OffsetDateTime tomorrow = today.plusDays(1);
        confirmed(everestId, aliceId, tomorrow.withHour(11).withMinute(0), tomorrow.withHour(12).withMinute(0), requestedAt);
        waitlisted(everestId, bobId, tomorrow.withHour(11).withMinute(0), tomorrow.withHour(12).withMinute(0));
    }

    private ResourceRecord resource(String name, int capacity) {
        ResourceRecord record = new ResourceRecord();
        record.id = UUID.randomUUID().toString();
        record.name = name;
        record.capacity = capacity;
        em.persist(record);
        return record;
    }

    private UserRecord user(String name, String email) {
        UserRecord record = new UserRecord();
        record.id = UUID.randomUUID().toString();
        record.attendeeId = UUID.randomUUID().toString();
        record.name = name;
        record.email = email;
        record.password = BcryptUtil.bcryptHash("password");
        em.persist(record);
        return record;
    }

    private void confirmed(ResourceId resourceId, AttendeeId attendeeId, OffsetDateTime start, OffsetDateTime end,
            OffsetDateTime requestedAt) {
        Booking booking = Booking.request(BookingId.generate(), resourceId, attendeeId,
                TimeSlot.create(start, end), requestedAt);
        booking.confirm();
        bookings.save(booking);
    }

    private void waitlisted(ResourceId resourceId, AttendeeId attendeeId, OffsetDateTime start, OffsetDateTime end) {
        bookings.save(Booking.request(BookingId.generate(), resourceId, attendeeId,
                TimeSlot.create(start, end), OffsetDateTime.now(), true));
    }
}
