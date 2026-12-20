package io.github.hl7express.message;

import io.github.hl7express.HL7Encoding;
import io.github.hl7express.HL7Serializable;

import java.time.*;
import java.util.*;

public class HL7Field implements HL7Serializable {
    private final HL7Encoding encoding;
    private final TreeMap<Integer, HL7Component> components = new TreeMap<>();

    public HL7Field() {
        this(HL7Encoding.DEFAULT);
    }

    public HL7Field(HL7Encoding encoding) {
        this.encoding = encoding;
    }

    /**
     * Returns a live, unmodifiable view of stored component numbers in ascending order.
     */
    public SortedSet<Integer> getComponentNumbers() {
        return Collections.unmodifiableSortedSet(components.navigableKeySet());
    }

    public HL7Component getComponent(int component) {
        if (component < 1) {
            throw new IndexOutOfBoundsException("Component index must be greater than zero");
        }

        return components.get(component);
    }

    // ---

    public String get() {
        return get(1);  // High use case for getting only the first component/subcomponent
    }

    public String get(int component) {
        return get(component, 1);
    }

    public String get(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.get(subcomponent);
    }

    public void set(String value) {
        set(1, 1, value);
    }

    public void set(int component, String value) {
        set(component, 1, value);
    }

    public void set(int component, int subcomponent, String value) {
        HL7Component c = Optional.ofNullable(getComponent(component)).orElseGet(() -> new HL7Component(encoding));
        c.set(subcomponent, value);
        components.put(component, c);
    }

    public Integer getInteger() {
        return getInteger(1);
    }

    public Integer getInteger(int component) {
        return getInteger(component, 1);
    }

    public Integer getInteger(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getInteger(subcomponent);
    }

    public Long getLong() {
        return getLong(1);
    }

    public Long getLong(int component) {
        return getLong(component, 1);
    }

    public Long getLong(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getLong(subcomponent);
    }

    public Boolean getBoolean() {
        return getBoolean(1);
    }

    public Boolean getBoolean(int component) {
        return getBoolean(component, 1);
    }

    public Boolean getBoolean(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getBoolean(subcomponent);
    }

    public LocalDate getDate() {
        return getDate(1);
    }

    public LocalDate getDate(int component) {
        return getDate(component, 1);
    }

    public LocalDate getDate(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getDate(subcomponent);
    }

    public LocalTime getTime() {
        return getTime(1);
    }

    public LocalTime getTime(int component) {
        return getTime(component, 1);
    }

    public LocalTime getTime(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getTime(subcomponent);
    }

    public LocalDateTime getDateTime() {
        return getDateTime(1);
    }

    public LocalDateTime getDateTime(int component) {
        return getDateTime(component, 1);
    }

    public LocalDateTime getDateTime(int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getDateTime(subcomponent);
    }

    public OffsetDateTime getDateTimeWithZone(ZoneId zoneId) {
        return getDateTimeWithZone(zoneId, 1);
    }

    public OffsetDateTime getDateTimeWithZone(ZoneId zoneId, int component) {
        return getDateTimeWithZone(zoneId, component, 1);
    }

    public OffsetDateTime getDateTimeWithZone(ZoneId zoneId, int component, int subcomponent) {
        HL7Component c = getComponent(component);
        return c == null ? null : c.getDateTimeWithZone(subcomponent, zoneId);
    }

    // ---

    public static Builder builder() {
        return builder(HL7Encoding.DEFAULT);
    }

    public static Builder builder(HL7Encoding encoding) {
        return new Builder(encoding);
    }

    public static HL7Field deserialize(String text) {
        return deserialize(text, HL7Encoding.DEFAULT);
    }

    public static HL7Field deserialize(String text, HL7Encoding encoding) {
        HL7Field f = new HL7Field(encoding);
        int component = 0;
        for (String value : encoding.getComponentSeparatorPattern().split(text, -1)) {
            component++;
            if (value.isEmpty()) {
                continue;  // Do not insert empty components into the tree
            }
            f.components.put(component, HL7Component.deserialize(value, encoding));
        }
        return f;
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

        int lastKey = components.isEmpty() ? 0 : components.lastKey();
        for (int component = 1; component <= lastKey; component++) {
            if (component > 1) {
                sb.append(encoding.getComponentSeparator());
            }

            HL7Component c = components.get(component);
            if (c == null) {
                continue;
            }

            sb.append(c.serialize(encoding));
        }

        return sb.toString();
    }

    public static final class Builder {
        private final HL7Field field;

        private Builder(HL7Encoding encoding) {
            this.field = new HL7Field(encoding);
        }

        public Builder set(String... values) {
            int component = 0;
            for (String value : values) {
                field.set(++component, 1, value);
            }
            return this;
        }

        public Builder set(int component, String... values) {
            int subcomponent = 0;
            for (String value : values) {
                field.set(component, ++subcomponent, value);
            }
            return this;
        }

        public Builder set(int component, int subcomponent, String value) {
            field.set(component, subcomponent, value);
            return this;
        }

        /**
         * Returns the mutable field assembled by this builder.
         */
        public HL7Field build() {
            return field;
        }
    }
}
