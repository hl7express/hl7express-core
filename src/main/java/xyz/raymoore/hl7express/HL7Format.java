package xyz.raymoore.hl7express;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.Locale;

/**
 * Shared HL7 date and time formatters.
 */
public final class HL7Format {
    //** The HL7 value is assumed to be yyyyMMdd
    public static final DateTimeFormatter DATE = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4)
            .appendPattern("MMdd")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    //** The HL7 value is assumed to be HHmm[ss] with optional fractional seconds and offset
    public static final DateTimeFormatter TIME = new DateTimeFormatterBuilder()
            .appendPattern("HHmm")
            .optionalStart()
            .appendPattern("ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 1, 4, true)
            .optionalEnd()
            .optionalEnd()
            .appendPattern("[xx]")
            .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    //** The HL7 value is assumed to be yyyyMMddHHmm[ss] with optional fractional seconds and offset
    public static final DateTimeFormatter DATE_TIME = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4)
            .appendPattern("MMddHHmm")
            .optionalStart()
            .appendPattern("ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 1, 4, true)
            .optionalEnd()
            .optionalEnd()
            .appendPattern("[xx]")
            .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private HL7Format() {
    }
}
