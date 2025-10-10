package com.dvv.taskflow.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;

import org.postgresql.util.PGobject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;

import java.util.List;

@Configuration
public class JdbcJsonbConfig {

    @Bean
    public JdbcCustomConversions jdbcCustomConversions(ObjectMapper mapper) {
        return new JdbcCustomConversions(
                List.of(
                        new JsonNodeToPGobjectConverter(mapper),
                        new PGobjectToJsonNodeConverter(mapper)));
    }

    final class PGobjectToJsonNodeConverter implements Converter<PGobject, JsonNode> {
        private final ObjectMapper mapper;

        PGobjectToJsonNodeConverter(ObjectMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public JsonNode convert(PGobject source) {
            if (source == null || source.getValue() == null)
                return NullNode.getInstance();
            try {
                return mapper.readTree(source.getValue());
            } catch (Exception e) {
                throw new RuntimeException("Failed to convert PGobject to JsonNode", e);
            }
        }
    }

    final class JsonNodeToPGobjectConverter implements Converter<JsonNode, PGobject> {
        private final ObjectMapper mapper;

        JsonNodeToPGobjectConverter(ObjectMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public PGobject convert(JsonNode source) {
            if (source == null || source.isNull())
                return null;
            try {
                PGobject pgObject = new PGobject();
                pgObject.setType("jsonb");
                pgObject.setValue(mapper.writeValueAsString(source));
                return pgObject;
            } catch (Exception e) {
                throw new RuntimeException("Failed to convert JsonNode to PGobject", e);
            }
        }
    }

}