package com.cycrilabs.vuestra.jax.rs.ext.jsonb.deserializers;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

import jakarta.json.JsonValue;
import jakarta.json.bind.serializer.DeserializationContext;
import jakarta.json.bind.serializer.JsonbDeserializer;
import jakarta.json.stream.JsonParser;

public class LocalDateTimeDeserializer implements JsonbDeserializer<LocalDateTime> {
    public static final DateTimeFormatter FORMATTER = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .optionalStart()
            .appendLiteral('T')
            .appendPattern("HH:mm")
            .optionalStart()
            .appendPattern(":ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 3, 9, true)
            .optionalEnd()
            .optionalEnd()
            .optionalStart()
            .appendOffset("+HH:mm", "Z")
            .optionalEnd()
            .optionalEnd()
            .toFormatter();

    @Override
    public LocalDateTime deserialize(final JsonParser jsonParser,
            final DeserializationContext deserializationContext, final Type type) {
        final JsonValue jsonValue = jsonParser.getValue();
        if (jsonValue.getValueType() == JsonValue.ValueType.NULL) {
            return null;
        }
        return FORMATTER.parse(jsonParser.getString(), LocalDateTime::from);
    }
}
