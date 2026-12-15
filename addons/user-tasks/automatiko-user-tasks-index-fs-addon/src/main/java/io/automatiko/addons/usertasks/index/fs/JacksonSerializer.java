package io.automatiko.addons.usertasks.index.fs;

import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

import io.automatiko.engine.workflow.json.EverythingTypeResolverBuilder;
import com.googlecode.cqengine.persistence.support.serialization.PersistenceConfig;
import com.googlecode.cqengine.persistence.support.serialization.PojoSerializer;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class JacksonSerializer implements PojoSerializer<CQEngineUserTaskInfo> {

    private ObjectMapper mapper;

    public JacksonSerializer(Class<CQEngineUserTaskInfo> objectType, PersistenceConfig persistenceConfig) {
        this();
    }

    public JacksonSerializer() {

        // Jackson 2 defaults keep the index format compatible with data stored by earlier versions
        this.mapper = JsonMapper.builderWithJackson2Defaults()
                .setDefaultTyping(new EverythingTypeResolverBuilder(
                        BasicPolymorphicTypeValidator.builder().allowIfSubType(Object.class).build(), As.PROPERTY))
                .build();
    }

    @Override
    public byte[] serialize(CQEngineUserTaskInfo object) {

        try {
            return mapper.writeValueAsBytes(object);
        } catch (JacksonException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public CQEngineUserTaskInfo deserialize(byte[] bytes) {
        try {
            return mapper.readValue(bytes, CQEngineUserTaskInfo.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
