package xyz.raymoore.hl7express.message;

import xyz.raymoore.hl7express.HL7Encoding;
import xyz.raymoore.hl7express.HL7Serializable;

import java.time.*;
import java.util.*;

/**
 * Holds a component's subcomponent values and provides typed conversions.
 */
public class HL7Component implements HL7Serializable {
    private final HL7Encoding encoding;

    /**
     * The subcomponent values of an HL7 component, usually a single value.
     */
    private final List<HL7Subcomponent> subcomponents = new ArrayList<>(1);

    public HL7Component() {
        this(HL7Encoding.DEFAULT);
    }

    public HL7Component(HL7Encoding encoding) {
        this.encoding = encoding;
    }

    public List<HL7Subcomponent> getSubcomponents() {
        return subcomponents;
    }

    public HL7Subcomponent getSubcomponent(int subcomponent) {
        if (subcomponent < 1) {
            throw new IndexOutOfBoundsException("Subcomponent index must be greater than zero");
        } else if (subcomponent > subcomponents.size()) {
            return null;
        }

        return subcomponents.get(subcomponent - 1);  // Stored as array
    }

    // ---

    public String get() {
        return get(1);
    }

    public String get(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.get();
    }

    public void set(String value) {
        set(1, value);
    }

    public void set(int subcomponent, String value) {
        HL7Subcomponent s = getSubcomponent(subcomponent);

        if (Objects.nonNull(s)) {
            s.set(value);
            return;
        }

        while (subcomponents.size() < subcomponent) {
            subcomponents.add(null);
        }
        subcomponents.set(subcomponent - 1, new HL7Subcomponent(value));
    }

    public Integer getInteger() {
        return getInteger(1);
    }

    public Integer getInteger(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toInteger();
    }

    public Long getLong() {
        return getLong(1);
    }

    public Long getLong(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toLong();
    }

    public Boolean getBoolean() {
        return getBoolean(1);
    }

    public Boolean getBoolean(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toBoolean();
    }

    public LocalDate getDate() {
        return getDate(1);
    }

    public LocalDate getDate(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toDate();
    }

    public LocalTime getTime() {
        return getTime(1);
    }

    public LocalTime getTime(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toTime();
    }

    public LocalDateTime getDateTime() {
        return getDateTime(1);
    }

    public LocalDateTime getDateTime(int subcomponent) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toDateTime();
    }

    public OffsetDateTime getDateTimeWithZone(ZoneId zoneId) {
        return getDateTimeWithZone(1, zoneId);
    }

    public OffsetDateTime getDateTimeWithZone(int subcomponent, ZoneId zoneId) {
        HL7Subcomponent s = getSubcomponent(subcomponent);
        return s == null ? null : s.toDateTimeWithZone(zoneId);
    }

    // ---

    public static HL7Component deserialize(String text) {
        return deserialize(text, HL7Encoding.DEFAULT);
    }

    public static HL7Component deserialize(String text, HL7Encoding encoding) {
        HL7Component c = new HL7Component(encoding);
        for (String value : encoding.getSubcomponentSeparatorPattern().split(text, -1)) {
            HL7Subcomponent s = value.isEmpty() ? null : new HL7Subcomponent(encoding.unescape(value));
            c.getSubcomponents().add(s);
        }
        return c;
    }

    @Override
    public String toString() {
        return serialize();
    }

    @Override
    public String serialize() {
        return serialize(encoding);
    }

    @Override
    public String serialize(HL7Encoding encoding) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < subcomponents.size(); i++) {
            if (i > 0) {
                sb.append(encoding.getSubcomponentSeparator());
            }

            HL7Subcomponent s = subcomponents.get(i);
            if (s == null || s.get() == null) {
                continue;
            }
            sb.append(encoding.escape(s.get()));
        }

        return sb.toString();
    }
}
