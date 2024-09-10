package com.futuredyme.ServiceLayers.Utils.MicrosoftGraph;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.microsoft.graph.models.*;
import com.microsoft.kiota.serialization.KiotaJsonSerialization;
import com.microsoft.kiota.serialization.Parsable;

import java.io.IOException;

public class MicrosoftGraphModule extends SimpleModule {

    public MicrosoftGraphModule() {
        // Register your serializer for specific types or even generically
        addSerializer(Event.class, new MicrosoftGraphSerializer<>(Event.class));
        addSerializer(Attendee.class, new MicrosoftGraphSerializer<>(Attendee.class));
        addSerializer(EmailAddress.class, new MicrosoftGraphSerializer<>(EmailAddress.class));
        // You can add more classes or use inheritance for generalizations
    }

    public static class MicrosoftGraphSerializer<T extends Parsable> extends StdSerializer<T> {

        protected MicrosoftGraphSerializer(Class<T> t) {
            super(t);
        }

        @Override
        public void serialize(T value, JsonGenerator gen, SerializerProvider provider) throws IOException {
            // Use Kiota's serializer to handle serialization logic
            String json = KiotaJsonSerialization.serializeAsString(value);
            gen.writeRawValue(json); // Write the raw JSON string
        }
    }
}

