package fr.dllv.booking.domain.shared.valueobject;

import fr.dllv.booking.domain.booking.valueobject.BookingId;
import fr.dllv.booking.domain.booking.valueobject.ResourceId;
import fr.dllv.booking.domain.shared.exception.InvalidIdentifierException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdentifierTest {

    @Test
    void generate_produces_a_valid_uuid_v4() {
        BookingId id = BookingId.generate();

        assertThat(id.toString()).matches(
                "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");
    }

    @Test
    void generate_produces_unique_values() {
        assertThat(BookingId.generate().toString()).isNotEqualTo(BookingId.generate().toString());
    }

    @Test
    void from_string_accepts_a_valid_uuid() {
        String uuid = "f47ac10b-58cc-4372-a567-0e02b2c3d479";

        assertThat(BookingId.fromString(uuid).toString()).isEqualTo(uuid);
    }

    @Test
    void from_string_rejects_an_invalid_uuid() {
        assertThatThrownBy(() -> BookingId.fromString("not-a-uuid"))
                .isInstanceOf(InvalidIdentifierException.class);
    }

    @Test
    void equality_is_value_based() {
        String uuid = "f47ac10b-58cc-4372-a567-0e02b2c3d479";

        assertThat(BookingId.fromString(uuid)).isEqualTo(BookingId.fromString(uuid));
    }

    @Test
    void two_identifiers_of_different_types_are_never_equal() {
        String uuid = "f47ac10b-58cc-4372-a567-0e02b2c3d479";

        // Meme chaine UUID, mais types differents -> non egaux (type-safety).
        assertThat(BookingId.fromString(uuid)).isNotEqualTo(ResourceId.fromString(uuid));
    }
}
