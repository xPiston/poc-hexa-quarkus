package fr.dllv.booking.application.booking.support;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

/**
 * Traduit une date scalaire (ISO 8601, avec ou sans offset) recue d'un
 * adapter primaire en OffsetDateTime. Equivalent du `new DateTimeImmutable($s)`
 * cote PHP, qui accepte aussi bien "2026-07-10T10:00:00" que
 * "2026-07-10T10:00:00+02:00". Une date sans offset est consideree UTC.
 */
public final class FlexibleDateTime {

    private FlexibleDateTime() {
    }

    public static OffsetDateTime parse(String value) {
        try {
            return OffsetDateTime.parse(value);
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(value).atOffset(ZoneOffset.UTC);
        }
    }
}
