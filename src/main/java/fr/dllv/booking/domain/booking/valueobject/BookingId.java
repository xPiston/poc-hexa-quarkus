package fr.dllv.booking.domain.booking.valueobject;

import fr.dllv.booking.domain.shared.valueobject.Identifier;

public final class BookingId extends Identifier {

    private BookingId(String value) {
        super(value);
    }

    public static BookingId fromString(String value) {
        return new BookingId(requireValidUuid(BookingId.class, value));
    }

    public static BookingId generate() {
        return new BookingId(generateUuidV4());
    }
}
