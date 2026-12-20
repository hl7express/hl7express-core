package io.github.hl7express;

import java.util.regex.Pattern;

/**
 * Immutable HL7 delimiter configuration and text-value escaping.
 * Supports delimiter escapes, {@code .br}, {@code X0A}, and {@code X0D}.
 * Escape only literal values, not an entire serialized message.
 */
public final class HL7Encoding {
    public static final HL7Encoding DEFAULT = new HL7Encoding();

    // Serialization
    private final char fieldSeparator;
    private final char componentSeparator;
    private final char repetitionSeparator;
    private final char escapeCharacter;
    private final char subcomponentSeparator;

    // Deserialization
    private final Pattern fieldSeparatorPattern;
    private final Pattern componentSeparatorPattern;
    private final Pattern repetitionSeparatorPattern;
    private final Pattern subcomponentSeparatorPattern;

    public HL7Encoding() {
        this("|", "^~\\&");
    }

    public HL7Encoding(String msh1, String msh2) {
        fieldSeparator = msh1.charAt(0);
        componentSeparator = msh2.charAt(0);
        repetitionSeparator = msh2.charAt(1);
        escapeCharacter = msh2.charAt(2);
        subcomponentSeparator = msh2.charAt(3);

        fieldSeparatorPattern = Pattern.compile(String.valueOf(fieldSeparator), Pattern.LITERAL);
        componentSeparatorPattern = Pattern.compile(String.valueOf(componentSeparator), Pattern.LITERAL);
        repetitionSeparatorPattern = Pattern.compile(String.valueOf(repetitionSeparator), Pattern.LITERAL);
        subcomponentSeparatorPattern = Pattern.compile(String.valueOf(subcomponentSeparator), Pattern.LITERAL);
    }

    public String escape(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            String code;
            if (c == fieldSeparator) {
                code = "F";
            } else if (c == componentSeparator) {
                code = "S";
            } else if (c == repetitionSeparator) {
                code = "R";
            } else if (c == escapeCharacter) {
                code = "E";
            } else if (c == subcomponentSeparator) {
                code = "T";
            } else if (c == '\r') {
                code = ".br";
            } else if (c == '\n') {
                if (i > 0 && text.charAt(i - 1) == '\r') continue;  // Handle CRLF as one line break
                code = ".br";
            } else {
                sb.append(c);
                continue;
            }
            sb.append(escapeCharacter).append(code).append(escapeCharacter);
        }
        return sb.toString();
    }

    /**
     * Decodes supported escapes in a text value; {@code .br} becomes a line feed.
     *
     * @throws IllegalArgumentException if an escape is unsupported or unterminated
     */
    public String unescape(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != escapeCharacter) {
                sb.append(c);
                continue;
            }
            int end = text.indexOf(escapeCharacter, i + 1);
            char decoded = decode(text, end, i);
            sb.append(decoded);
            i = end;
        }
        return sb.toString();
    }

    /**
     * Decodes the escape sequence between the delimiter indices {@code i} and {@code end}.
     *
     * @throws IllegalArgumentException if {@code end} is negative or the escape is unsupported
     */
    private char decode(String text, int end, int i) {
        if (end < 0) {
            throw new IllegalArgumentException("Unterminated escape at index " + i);
        }

        String code = text.substring(i + 1, end);

        return switch (code) {
            case "F" -> fieldSeparator;
            case "S" -> componentSeparator;
            case "R" -> repetitionSeparator;
            case "E" -> escapeCharacter;
            case "T" -> subcomponentSeparator;
            case "X0A", ".br" -> '\n';
            case "X0D" -> '\r';
            default -> throw new IllegalArgumentException("Unsupported escape at index " + i);
        };
    }

    public char getFieldSeparator() {
        return fieldSeparator;
    }

    /**
     * Returns the four encoding characters in MSH-2 order.
     */
    public String getEncodingCharacters() {
        return new String(new char[]{
                componentSeparator, repetitionSeparator, escapeCharacter, subcomponentSeparator
        });
    }

    public char getComponentSeparator() {
        return componentSeparator;
    }

    public char getRepetitionSeparator() {
        return repetitionSeparator;
    }

    public char getEscapeCharacter() {
        return escapeCharacter;
    }

    public char getSubcomponentSeparator() {
        return subcomponentSeparator;
    }

    public Pattern getFieldSeparatorPattern() {
        return fieldSeparatorPattern;
    }

    public Pattern getRepetitionSeparatorPattern() {
        return repetitionSeparatorPattern;
    }

    public Pattern getComponentSeparatorPattern() {
        return componentSeparatorPattern;
    }

    public Pattern getSubcomponentSeparatorPattern() {
        return subcomponentSeparatorPattern;
    }

    /**
     * Returns MSH-1 followed by the four MSH-2 characters.
     */
    @Override
    public String toString() {
        return fieldSeparator + getEncodingCharacters();
    }
}
