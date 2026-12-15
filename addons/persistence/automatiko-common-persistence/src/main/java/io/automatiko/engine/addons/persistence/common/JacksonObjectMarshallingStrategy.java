package io.automatiko.engine.addons.persistence.common;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ServiceLoader;

import io.automatiko.engine.addons.persistence.jackson.ObjectMapperCustomizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

import io.automatiko.engine.workflow.json.EverythingTypeResolverBuilder;

import io.automatiko.engine.api.marshalling.ObjectMarshallingStrategy;
import io.automatiko.engine.api.workflow.Process;

public class JacksonObjectMarshallingStrategy implements ObjectMarshallingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(JacksonObjectMarshallingStrategy.class);

    protected ObjectMapper mapper;

    public JacksonObjectMarshallingStrategy(Process<?> process) {
        // Jackson 2 defaults keep the persisted format compatible with data stored by earlier versions
        JsonMapper.Builder builder = JsonMapper.builderWithJackson2Defaults()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .setDefaultTyping(new EverythingTypeResolverBuilder(
                        BasicPolymorphicTypeValidator.builder().allowIfSubType(Object.class).build(), As.PROPERTY))
                .addHandler(new UnknownTypeProblemHandler());

        ServiceLoader<ObjectMapperCustomizer> customizers = ServiceLoader.load(ObjectMapperCustomizer.class);
        for (ObjectMapperCustomizer customizer : customizers) {
            customizer.customize(builder);
        }
        this.mapper = builder.build();
    }

    @Override
    public boolean accept(Object object) {
        return true;
    }

    @Override
    public byte[] marshal(Context context, ObjectOutputStream os, Object object) throws IOException {
        return log(mapper.writeValueAsBytes(object));
    }

    @Override
    public Object unmarshal(String dataType, Context context, ObjectInputStream is, byte[] object,
            ClassLoader classloader) throws IOException, ClassNotFoundException {
        if (object.length == 0) {
            return null;
        }
        return mapper.readValue(log(object), Object.class);
    }

    @Override
    public Context createContext() {
        return null;
    }

    protected byte[] log(byte[] data) {
        logger.debug("Variable content:: {}", new String(data, StandardCharsets.UTF_8));

        return data;
    }

    public ObjectMapper mapper() {
        return mapper;
    }
}
