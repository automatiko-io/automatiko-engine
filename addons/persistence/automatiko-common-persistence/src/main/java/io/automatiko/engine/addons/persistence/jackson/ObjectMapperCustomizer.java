package io.automatiko.engine.addons.persistence.jackson;

import tools.jackson.databind.json.JsonMapper;

/**
 * Allows to customize the Jackson mapper used to marshal process instance variables. Implementations are discovered
 * with {@link java.util.ServiceLoader}.
 */
public interface ObjectMapperCustomizer {

    void customize(JsonMapper.Builder builder);

}
