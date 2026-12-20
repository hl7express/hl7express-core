package io.github.hl7express;

import io.github.hl7express.message.HL7Segment;

import java.util.*;
import java.util.function.Consumer;

public class HL7Message implements HL7Serializable {
    private final HL7Encoding encoding;
    private final List<HL7Segment> segments = new ArrayList<>();

    public HL7Message() {
        this(HL7Encoding.DEFAULT);
    }

    private HL7Message(HL7Encoding encoding) {
        this.encoding = encoding;
    }

    /**
     * Returns the encoding used by default when serializing this message.
     */
    public HL7Encoding getEncoding() {
        return encoding;
    }

    public HL7Segment getSegment(String code) {
        for (HL7Segment segment : segments) {
            if (code.equals(segment.getCode())) {
                return segment;
            }
        }

        return null;
    }

    public List<HL7Segment> getSegments() {
        return segments;
    }

    public List<HL7Segment> getSegments(String code) {
        return segments.stream().filter(segment -> code.equals(segment.getCode())).toList();
    }

    public List<HL7Segment> getSegmentNotes(HL7Segment parent) {
        List<HL7Segment> notes = new ArrayList<>();

        int start = segments.indexOf(parent);
        if (start < 0) {
            return Collections.emptyList();
        }

        for (int i = start + 1; i < segments.size(); i++) {
            HL7Segment s = segments.get(i);
            if (HL7Segment.Code.NTE.equals(s.getCode())) {
                notes.add(s);
            } else {
                return notes;
            }
        }

        return notes;
    }

    // ---

    public static Builder builder() {
        return builder(HL7Encoding.DEFAULT);
    }

    public static Builder builder(HL7Encoding encoding) {
        return new Builder(encoding);
    }

    public static HL7Message deserialize(String text) {
        String header = text.lines().findFirst().orElse("");
        if (header.length() < 8 || !header.startsWith(HL7Segment.Code.MSH)) {
            throw new IllegalArgumentException("Message must begin with MSH and its encoding characters");
        }

        String msh1 = header.substring(3, 4);
        String msh2 = header.substring(4, 8);
        return deserialize(text, new HL7Encoding(msh1, msh2));
    }

    public static HL7Message deserialize(String text, HL7Encoding encoding) {
        HL7Message message = new HL7Message(encoding);
        for (String value : text.lines().toList()) {
            if (value.isEmpty()) {
                continue;
            }
            message.segments.add(HL7Segment.deserialize(value, encoding));
        }
        return message;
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

        for (HL7Segment segment : segments) {
            if (segment == null) {
                continue;
            }
            sb.append(segment.serialize(encoding));
            sb.append('\r');
        }

        return sb.toString();
    }

    public static final class Builder {
        private final HL7Message message;

        private Builder(HL7Encoding encoding) {
            this.message = new HL7Message(Objects.requireNonNull(encoding, "encoding"));
        }

        /**
         * Appends the supplied segment by reference.
         */
        public Builder segment(HL7Segment segment) {
            message.segments.add(segment);
            return this;
        }

        public Builder segment(String code, Consumer<HL7Segment> configure) {
            HL7Segment segment = new HL7Segment(code, message.encoding);
            configure.accept(segment);
            return segment(segment);
        }

        /**
         * Returns the mutable message assembled by this builder.
         */
        public HL7Message build() {
            return message;
        }
    }
}
