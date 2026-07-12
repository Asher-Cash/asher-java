package cash.asher;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;

/**
 * Internal Jackson configuration shared by the whole SDK.
 *
 * <p>The API uses {@code snake_case} JSON field names; the SDK's Java records use
 * idiomatic {@code camelCase} component names. A single {@link ObjectMapper}, configured
 * with {@link PropertyNamingStrategies#SNAKE_CASE}, handles the translation in both
 * directions (request bodies and response parsing) so every model and param class stays
 * free of per-field {@code @JsonProperty} annotations.
 *
 * <p>Rather than pulling in the {@code jackson-datatype-jsr310} module (to keep
 * {@code jackson-databind} the SDK's only declared dependency), {@link Instant} fields are
 * (de)serialized with a small hand-rolled module: instants are written as their standard
 * ISO-8601 {@code Instant#toString()} form and parsed back with {@link Instant#parse}.
 */
final class AsherJson {

    static final ObjectMapper MAPPER = build();

    private AsherJson() {
    }

    private static ObjectMapper build() {
        var mapper = new ObjectMapper();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        var module = new SimpleModule("AsherInstantModule");
        module.addSerializer(Instant.class, new JsonSerializer<Instant>() {
            @Override
            public void serialize(Instant value, com.fasterxml.jackson.core.JsonGenerator gen,
                                   com.fasterxml.jackson.databind.SerializerProvider serializers) throws IOException {
                gen.writeString(value.toString());
            }
        });
        module.addDeserializer(Instant.class, new JsonDeserializer<Instant>() {
            @Override
            public Instant deserialize(com.fasterxml.jackson.core.JsonParser p,
                                        com.fasterxml.jackson.databind.DeserializationContext ctxt) throws IOException {
                String text = p.getValueAsString();
                if (text == null || text.isBlank()) {
                    return null;
                }
                try {
                    return Instant.parse(text);
                } catch (DateTimeParseException e) {
                    throw new IOException("Unable to parse '" + text + "' as an ISO-8601 instant", e);
                }
            }
        });
        mapper.registerModule(module);
        return mapper;
    }
}
