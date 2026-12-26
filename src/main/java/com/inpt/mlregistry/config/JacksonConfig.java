package com.inpt.mlregistry.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class JacksonConfig {

    @Bean
    public SimpleModule localeDateSerializationModule() {
        SimpleModule module = new SimpleModule("LocaleDateSerializationModule");

        module.addSerializer(LocalDate.class, new ValueSerializer<>() {
            @Override
            public void serialize(LocalDate value, JsonGenerator gen, SerializationContext ctxt) {
                if (value == null) {
                    gen.writeNull();
                } else {
                    gen.writeString(LocaleDateFormatter.formatDate(value));
                }
            }
        });

        module.addSerializer(LocalDateTime.class, new ValueSerializer<>() {
            @Override
            public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext ctxt) {
                if (value == null) {
                    gen.writeNull();
                } else {
                    gen.writeString(LocaleDateFormatter.formatDateTime(value));
                }
            }
        });

        return module;
    }
}
