package fr.dllv.booking.support;

import java.time.OffsetDateTime;

/**
 * Parse des dates locales courtes ("2026-07-10 10:00") en OffsetDateTime UTC,
 * pour garder les tests aussi lisibles que leurs equivalents PHP
 * (`new DateTimeImmutable('2026-07-10 10:00')`).
 */
public final class TestDates {

    private TestDates() {
    }

    public static OffsetDateTime at(String value) {
        String iso = value.trim().replace(' ', 'T');
        if (iso.length() == 16) {
            iso += ":00";
        }
        return OffsetDateTime.parse(iso + "Z");
    }
}
