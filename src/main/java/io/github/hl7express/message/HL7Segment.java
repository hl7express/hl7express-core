package io.github.hl7express.message;

import io.github.hl7express.HL7Encoding;
import io.github.hl7express.HL7Serializable;

import java.util.*;
import java.util.stream.Collectors;

public class HL7Segment implements HL7Serializable {
    private final HL7Encoding encoding;
    private final String code;
    private final TreeMap<Integer, List<HL7Field>> fields = new TreeMap<>();

    // ---

    public HL7Segment(String code) {
        this(code, HL7Encoding.DEFAULT);
    }

    public HL7Segment(String code, HL7Encoding encoding) {
        this.code = code;
        this.encoding = Objects.requireNonNull(encoding, "encoding");
    }

    public String getCode() {
        return code;
    }

    /**
     * Returns the segment's default encoding, including MSH-1 and MSH-2.
     */
    public HL7Encoding getEncoding() {
        return encoding;
    }

    // ---

    /**
     * Returns a live, unmodifiable view of stored field numbers in ascending order.
     * Each field number appears once regardless of its repetition count.
     * MSH-1 and MSH-2 are available through {@link #getEncoding()} only.
     */
    public SortedSet<Integer> getFieldNumbers() {
        return Collections.unmodifiableSortedSet(fields.navigableKeySet());
    }

    public HL7Field getField(int field) {
        if (field < 1) {
            throw new IndexOutOfBoundsException("Field index must be greater than zero");
        }
        List<HL7Field> repetitions = getFieldRepetitions(field);
        return repetitions.isEmpty() ? null : repetitions.get(0);
    }

    public List<HL7Field> getFieldRepetitions(int field) {
        if (field < 1) {
            throw new IndexOutOfBoundsException("Field index must be greater than zero");
        }
        return fields.getOrDefault(field, Collections.emptyList());
    }

    // ---

    public void setField(int field, HL7Field... repetitions) {
        if (Code.MSH.equals(code) && (field == 1 || field == 2)) {
            throw new IllegalArgumentException("Configure MSH-1 and MSH-2 through HL7Encoding");
        }
        this.fields.put(field, Arrays.stream(repetitions)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    // ---

    public static Builder builder(String code) {
        return builder(code, HL7Encoding.DEFAULT);
    }

    public static Builder builder(String code, HL7Encoding encoding) {
        return new Builder(code, encoding);
    }

    public static HL7Segment deserialize(String text) {
        return deserialize(text, HL7Encoding.DEFAULT);
    }

    /**
     * Parses one segment without its terminating carriage return.
     * Encoding discovery and validation belong to message deserialization.
     */
    public static HL7Segment deserialize(String text, HL7Encoding encoding) {
        String[] values = encoding.getFieldSeparatorPattern().split(text, -1);
        HL7Segment segment = new HL7Segment(values[0], encoding);

        // MSH-1 is the separator itself, so values[1] is MSH-2 and values[2] is MSH-3.
        boolean msh = Code.MSH.equals(segment.getCode());
        for (int i = msh ? 2 : 1; i < values.length; i++) {
            if (values[i].isEmpty()) {
                continue;  // Do not insert empty fields into the tree
            }
            String[] subvalues = encoding.getRepetitionSeparatorPattern().split(values[i], -1);
            List<HL7Field> repetitions = Arrays.stream(subvalues)
                    .map(value -> value.isEmpty() ? null : HL7Field.deserialize(value, encoding))
                    .collect(Collectors.toCollection(ArrayList::new));
            segment.fields.put(msh ? i + 1 : i, repetitions);
        }

        return segment;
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
        StringBuilder sb = new StringBuilder(code);

        int start = 1;
        if (Code.MSH.equals(code)) {
            sb.append(encoding);
            start = 3;
        }

        int lastKey = fields.isEmpty() ? 0 : fields.lastKey();
        for (int field = start; field <= lastKey; field++) {
            sb.append(encoding.getFieldSeparator());

            List<HL7Field> repetitions = fields.get(field);
            if (repetitions == null) {
                continue;
            }

            for (int i = 0; i < repetitions.size(); i++) {
                if (i > 0) {
                    sb.append(encoding.getRepetitionSeparator());
                }

                HL7Field repetition = repetitions.get(i);
                if (repetition == null) {
                    continue;
                }
                sb.append(repetition.serialize(encoding));
            }
        }

        return sb.toString();
    }

    public static final class Builder {
        private final HL7Segment segment;

        private Builder(String code, HL7Encoding encoding) {
            this.segment = new HL7Segment(code, encoding);
        }

        public Builder field(int field, String value) {
            return field(field, HL7Field.builder(segment.encoding).set(value).build());
        }

        public Builder field(int field, String... values) {
            return field(field, HL7Field.builder(segment.encoding).set(values).build());
        }

        public Builder field(int field, HL7Field... repetitions) {
            segment.setField(field, repetitions);
            return this;
        }

        /**
         * Returns the mutable segment assembled by this builder.
         */
        public HL7Segment build() {
            return segment;
        }
    }

    public interface Code {
        String ACC = "ACC";
        String AIG = "AIG";
        String AIL = "AIL";
        String AIP = "AIP";
        String AIS = "AIS";
        String AL1 = "AL1";
        String APR = "APR";
        String ARQ = "ARQ";
        String ARV = "ARV";
        String AUT = "AUT";
        String BHS = "BHS";
        String BLG = "BLG";
        String BTS = "BTS";
        String CDM = "CDM";
        String CON = "CON";
        String CTD = "CTD";
        String DB1 = "DB1";
        String DG1 = "DG1";
        String DRG = "DRG";
        String DSC = "DSC";
        String ERR = "ERR";
        String EVN = "EVN";
        String FHS = "FHS";
        String FT1 = "FT1";
        String FTS = "FTS";
        String GT1 = "GT1";
        String IAM = "IAM";
        String IN1 = "IN1";
        String IN2 = "IN2";
        String IN3 = "IN3";
        String IPC = "IPC";
        String LCC = "LCC";
        String LCH = "LCH";
        String LDP = "LDP";
        String LOC = "LOC";
        String LRL = "LRL";
        String MFA = "MFA";
        String MFE = "MFE";
        String MFI = "MFI";
        String MRG = "MRG";
        String MSA = "MSA";
        String MSH = "MSH";
        String NK1 = "NK1";
        String NTE = "NTE";
        String OBR = "OBR";
        String OBX = "OBX";
        String OM1 = "OM1";
        String OM2 = "OM2";
        String OM3 = "OM3";
        String OM4 = "OM4";
        String OM5 = "OM5";
        String OM6 = "OM6";
        String OM7 = "OM7";
        String ORC = "ORC";
        String ORG = "ORG";
        String PD1 = "PD1";
        String PID = "PID";
        String PR1 = "PR1";
        String PRA = "PRA";
        String PRB = "PRB";
        String PRC = "PRC";
        String PRD = "PRD";
        String PRT = "PRT";
        String PV1 = "PV1";
        String PV2 = "PV2";
        String QAK = "QAK";
        String QID = "QID";
        String QPD = "QPD";
        String RCP = "RCP";
        String RF1 = "RF1";
        String RGS = "RGS";
        String RXA = "RXA";
        String RXC = "RXC";
        String RXD = "RXD";
        String RXE = "RXE";
        String RXG = "RXG";
        String RXO = "RXO";
        String RXR = "RXR";
        String SAC = "SAC";
        String SCH = "SCH";
        String SFT = "SFT";
        String SPM = "SPM";
        String STF = "STF";
        String TCD = "TCD";
        String TQ1 = "TQ1";
        String TQ2 = "TQ2";
        String TXA = "TXA";
    }
}
