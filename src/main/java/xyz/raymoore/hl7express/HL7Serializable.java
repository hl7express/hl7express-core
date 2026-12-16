package xyz.raymoore.hl7express;

/**
 * Defines serialization to HL7 text.
 */
public interface HL7Serializable {

    /**
     * Returns the HL7 text representation of this element.
     *
     * @return the HL7 text representation
     */
    default String serialize() {
        return serialize(HL7Encoding.DEFAULT);
    }

    /**
     * Returns this element's HL7 text using the supplied delimiter configuration.
     *
     * @param encoding the delimiter configuration
     * @return the HL7 text representation
     */
    String serialize(HL7Encoding encoding);
}
