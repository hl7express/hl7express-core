# HL7 Express Core

HL7 Express Core is a Java 17 library for building, parsing, transforming, and serializing HL7 v2 messages. Its Maven coordinates are `io.github.hl7express:hl7express-core`.

## Introduction

HL7 v2 is a “non-standard standard.” It defines segments, fields, and data types, but real interfaces often bend those rules. A sender may put a coded-with-exceptions value with subcomponents in a field whose declared type has no subcomponents.

HL7 Express Core treats a message as a tree of segments, fields, repetitions, components, and subcomponents. Delimiters mark the structure, and escapes let those same characters appear in values. Validation is deliberately lightweight so you can work with the messages your interfaces actually send and build segments with locally defined codes.

The examples below use this [SIU S14 message](src/test/resources/messages/siu-s14-0001.hl7).

```hl7
MSH|^~\&|||||20261212012345||SIU^S14|MOCK-00004|T|2.5.1
SCH||CASE-123|||||||120|MIN|^^^20261212010000|||||||||RM123^MOORE^RAY|||||Unposted^Unposted^SCHEDULING
PID|1||123456^^^ACMEHEALTH^MR~~999999^^^ACME-MPI^PI||MORGAN^JAMIE^LEE||19850314|F|||123 MAIN ST&MAIN ST&123^APT 404^BEVERLY HILLS^CA^90210^USA
RGS|1
AIS|1||12301^HIP REPLACEMENT
NTE|1||Left hip
NTE|2||This is a test of the \F\\S\\R\\E\\T\ encoding characters\.br\Second line.
AIL|1||^OR 123^^101010
AIP|1||1000000001^BENNETT^MAYA^^^^^^CMS^^^^NPI|Primary Surgeon
AIP|2||1000000002^PATEL^NINA^^^^^^CMS^^^^NPI|Anesthesiologist
```

## Building an HL7 Message

Field, component, and subcomponent positions start at 1. Pass multiple `HL7Field` values to create repetitions, using `null` for an empty repetition.

```java
import io.github.hl7express.HL7Message;
import io.github.hl7express.message.HL7Field;
import io.github.hl7express.message.HL7Segment;

HL7Message message = HL7Message.builder()
        .segment(HL7Segment.builder("MSH")
                .field(7, "20261212012345").field(9, "SIU", "S14")
                .field(10, "MOCK-00004").field(11, "T").field(12, "2.5.1")
                .build())
        .segment(HL7Segment.builder("SCH")
                .field(2, "CASE-123").field(9, "120").field(10, "MIN")
                .field(11, HL7Field.builder().set(4, "20261212010000").build())
                .field(20, "RM123", "MOORE", "RAY")
                .field(25, "Unposted", "Unposted", "SCHEDULING")
                .build())
        .segment(HL7Segment.builder("PID")
                .field(1, "1")
                .field(3, HL7Field.builder().set("123456", null, null, "ACMEHEALTH", "MR").build(),
                        null, HL7Field.builder().set("999999", null, null, "ACME-MPI", "PI").build())
                .field(5, "MORGAN", "JAMIE", "LEE").field(7, "19850314").field(8, "F")
                .field(11, HL7Field.builder()
                        .set(null, "APT 404", "BEVERLY HILLS", "CA", "90210", "USA")
                        .set(1, "123 MAIN ST", "MAIN ST", "123")
                        .build())
                .build())
        .segment(HL7Segment.builder("RGS").field(1, "1").build())
        .segment(HL7Segment.builder("AIS").field(1, "1").field(3, "12301", "HIP REPLACEMENT").build())
        .segment(HL7Segment.builder("NTE").field(1, "1").field(3, "Left hip").build())
        .segment(HL7Segment.builder("NTE").field(1, "2")
                .field(3, "This is a test of the |^~\\& encoding characters\nSecond line.")
                .build())
        .segment(HL7Segment.builder("AIL").field(1, "1").field(3, null, "OR 123", null, "101010").build())
        .segment(HL7Segment.builder("AIP").field(1, "1")
                .field(3, HL7Field.builder().set("1000000001", "BENNETT", "MAYA")
                        .set(9, "CMS").set(13, "NPI").build())
                .field(4, "Primary Surgeon").build())
        .segment(HL7Segment.builder("AIP").field(1, "2")
                .field(3, HL7Field.builder().set("1000000002", "PATEL", "NINA")
                        .set(9, "CMS").set(13, "NPI").build())
                .field(4, "Anesthesiologist").build())
        .build();
```

## Serializing an HL7 Message

The builder uses the default encoding characters (`|^~\&`). Serialization writes them into MSH and ends each segment with a carriage return.

```java
String raw = message.serialize();
```

## Deserializing an HL7 Message

Pass the raw message text to `deserialize` to rebuild the message tree.

```java
HL7Message parsed = HL7Message.deserialize(raw);
```

## Reading MSH-1 and MSH-2

MSH-1 and MSH-2 are encoding metadata. For both parsed and built messages, use
`getEncoding()` on the message or segment to read them.

```java
char fieldSeparator = parsed.getEncoding().getFieldSeparator();
String encodingCharacters = parsed.getEncoding().getEncodingCharacters();
```

Code that previously read these positions with `msh.getField(1)` or
`msh.getField(2)` now receives `null`. Traversal skips both positions and
keeps MSH-3 at field 3. Setting either position through a builder or
`setField` throws `IllegalArgumentException`. To customize delimiters, pass
an `HL7Encoding` to `HL7Message.builder(encoding)` or `serialize(encoding)`.

## Escaping and Unescaping

`HL7Encoding` defines the separators and escape character. Give the builders literal values. Serialization escapes them, and `HL7Message.deserialize` reads the encoding from MSH-1 and MSH-2 and unescapes supported sequences as it parses.
