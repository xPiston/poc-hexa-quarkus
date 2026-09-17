package fr.dllv.booking.infrastructure.persistence.jpa;

import fr.dllv.booking.domain.booking.entity.Booking;
import fr.dllv.booking.domain.booking.port.out.BookingRepository;
import fr.dllv.booking.domain.booking.valueobject.AttendeeId;
import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.BookingStatus;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.booking.valueobject.TimeSlot;
import fr.dllv.booking.infrastructure.persistence.jpa.entity.ResourceRecord;
import io.quarkus.arc.ClientProxy;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static fr.dllv.booking.support.TestDates.at;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'INTEGRATION : touche une vraie base PostgreSQL (Dev Services /
 * Testcontainers). Il prouve que JpaBookingRepository respecte le CONTRAT du
 * port, exactement comme la version InMemory. Chaque test tourne dans une
 * transaction annulee a la fin (@TestTransaction) : pas d'etat partage entre
 * tests, sans avoir a rejouer le schema (equivalent du resetSchema() Pest).
 */
@QuarkusTest
class JpaBookingRepositoryTest {

    @Inject
    EntityManager em;

    @Inject
    BookingRepository bookings;

    private ResourceId persistResourceRecord(int capacity) {
        ResourceId id = ResourceId.generate();
        ResourceRecord record = new ResourceRecord();
        record.id = id.toString();
        record.name = "Salle Everest";
        record.capacity = capacity;
        em.persist(record);
        em.flush();
        return id;
    }

    private TimeSlot slot(String start, String end) {
        return TimeSlot.create(at(start), at(end));
    }

    private Booking pendingBooking(ResourceId resourceId, TimeSlot slot) {
        return pendingBooking(resourceId, slot, "2026-07-01 09:00", false);
    }

    private Booking pendingBooking(ResourceId resourceId, TimeSlot slot, String requestedAt, boolean waitlisted) {
        return Booking.request(BookingId.generate(), resourceId, AttendeeId.generate(), slot, at(requestedAt),
                waitlisted);
    }

    @Test
    @TestTransaction
    void resout_le_port_sur_l_adapter_jpa() {
        // `bookings` est un client proxy CDI (bean @ApplicationScoped produit par
        // CompositionRoot) : on deballe l'instance reelle pour verifier l'adapter.
        Object real = bookings instanceof ClientProxy proxy ? proxy.arc_contextualInstance() : bookings;
        assertThat(real).isInstanceOf(JpaBookingRepository.class);
    }

    @Test
    @TestTransaction
    void persiste_puis_rehydrate_fidelement_une_reservation() {
        ResourceId resourceId = persistResourceRecord(1);
        TimeSlot slot = slot("2026-07-10 10:00", "2026-07-10 11:00");
        Booking booking = pendingBooking(resourceId, slot);

        bookings.save(booking);
        em.clear(); // vide le contexte de persistance : on force une vraie relecture DB

        var loaded = bookings.ofId(booking.id());

        assertThat(loaded).isPresent();
        assertThat(loaded.get().status()).isEqualTo(BookingStatus.PENDING);
        assertThat(loaded.get().resourceId()).isEqualTo(resourceId);
        assertThat(loaded.get().slot()).isEqualTo(slot);
    }

    @Test
    @TestTransaction
    void reflete_un_changement_d_etat_apres_re_sauvegarde() {
        ResourceId resourceId = persistResourceRecord(1);
        Booking booking = pendingBooking(resourceId, slot("2026-07-10 10:00", "2026-07-10 11:00"));
        bookings.save(booking);

        booking.confirm();
        bookings.save(booking);
        em.clear();

        assertThat(bookings.ofId(booking.id())).get().extracting(Booking::status).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    @TestTransaction
    void ne_retourne_que_les_reservations_qui_chevauchent_le_creneau() {
        ResourceId resourceId = persistResourceRecord(1);
        bookings.save(pendingBooking(resourceId, slot("2026-07-10 10:00", "2026-07-10 11:00")));
        bookings.save(pendingBooking(resourceId, slot("2026-07-10 14:00", "2026-07-10 15:00")));

        var overlapping = bookings.overlapping(resourceId, slot("2026-07-10 10:30", "2026-07-10 11:30"));

        assertThat(overlapping).hasSize(1);
    }

    @Test
    @TestTransaction
    void filtre_confirmees_liste_d_attente_et_en_attente_expirables() {
        ResourceId resourceId = persistResourceRecord(1);

        Booking confirmed = pendingBooking(resourceId, slot("2026-07-10 10:00", "2026-07-10 11:00"));
        confirmed.confirm();
        bookings.save(confirmed);

        bookings.save(pendingBooking(resourceId, slot("2026-07-10 10:00", "2026-07-10 11:00"),
                "2026-07-01 09:00", true));
        bookings.save(pendingBooking(resourceId, slot("2026-07-12 10:00", "2026-07-12 11:00"),
                "2026-07-01 08:00", false));

        OffsetDateTime threshold = at("2026-07-01 09:00");

        assertThat(bookings.confirmedForResource(resourceId)).hasSize(1);
        assertThat(bookings.waitlistedForResource(resourceId)).hasSize(1);
        assertThat(bookings.pendingRequestedBefore(threshold)).hasSize(1);
    }
}
