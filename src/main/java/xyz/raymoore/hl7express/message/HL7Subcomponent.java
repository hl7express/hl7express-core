package xyz.raymoore.hl7express.message;

import xyz.raymoore.hl7express.HL7Format;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;

/**
 * A subcomponent's literal text and its typed conversions.
 */
public class HL7Subcomponent {
    private String value;

    public HL7Subcomponent(String value) {
        this.value = value;
    }

    public String get() {
        return value;
    }

    public void set(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return Objects.toString(value, "");
    }

    public Integer toInteger() {
        return value == null ? null : Integer.parseInt(value);
    }

    public Long toLong() {
        return value == null ? null : Long.parseLong(value);
    }

    public Boolean toBoolean() {
        return value == null ? null : switch (value.toUpperCase(Locale.ROOT)) {
            case "Y", "YES", "T", "TRUE" -> true;
            case "N", "NO", "F", "FALSE" -> false;
            default -> null;
        };
    }

    public LocalDate toDate() {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value, HL7Format.DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public LocalTime toTime() {
        if (value == null) {
            return null;
        }
        try {
            return LocalTime.parse(value, HL7Format.TIME).withNano(0);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public LocalDateTime toDateTime() {
        if (value == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, HL7Format.DATE_TIME).withNano(0);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public OffsetDateTime toDateTimeWithZone(ZoneId zoneId) {
        LocalDateTime dateTime = toDateTime();
        if (dateTime == null) {
            return null;
        }

        ZoneOffset zoneOffset = getDateTimeOffset(value);
        if (zoneOffset == null && zoneId == null) {
            throw new DateTimeException("Timestamp has no offset and no zone was supplied");
        }

        if (Objects.nonNull(zoneOffset)) {
            return dateTime.atOffset(zoneOffset);  // Always use the HL7 offset if explicitly specified
        } else {
            return dateTime.atZone(zoneId).toOffsetDateTime();  // Fall back to provided zone for offset
        }
    }

    // ---

    private static ZoneOffset getDateTimeOffset(String text) {
        if (text == null) {
            return null;
        }
        int index = text.length() - 5;
        if (index > 0 && (text.charAt(index) == '+' || text.charAt(index) == '-')) {
            return ZoneOffset.of(text.substring(index));
        }
        return null;
    }
}
