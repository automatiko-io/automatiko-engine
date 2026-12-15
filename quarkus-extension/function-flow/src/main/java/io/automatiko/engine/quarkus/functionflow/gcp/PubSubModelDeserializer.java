package io.automatiko.engine.quarkus.functionflow.gcp;

import java.util.Base64;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.MapperConfig;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.introspect.Annotated;
import tools.jackson.databind.introspect.JacksonAnnotationIntrospector;

import io.automatiko.engine.api.Model;

/**
 * A dedicated JSON deserializer for pub sub of Google Cloud Platform e.g. Cloud Run
 *
 */
public abstract class PubSubModelDeserializer extends StdDeserializer<Model> {

    private static final long serialVersionUID = -6018654702544218753L;
    private ObjectMapper mapper = JsonMapper.builder().annotationIntrospector(IGNORE_DESERIALIZE_ANNOTATIONS).build();

    public PubSubModelDeserializer() {
        this(null);
    }

    public PubSubModelDeserializer(Class<?> vc) {
        super(vc);
    }

    protected abstract Class<? extends Model> type() throws Exception;

    @Override
    public Model deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        JsonNode node = ctxt.readTree(p);

        if (node.has("message")) {
            String data = node.get("message").get("data").asText();

            byte[] value = Base64.getDecoder().decode(data);

            try {
                Model d = (Model) mapper.readValue(value, type());

                return d;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                Model d = (Model) mapper.convertValue(node, type());

                return d;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static final JacksonAnnotationIntrospector IGNORE_DESERIALIZE_ANNOTATIONS = new JacksonAnnotationIntrospector() {

        private static final long serialVersionUID = -6870427120397562167L;

        @Override
        public Object findDeserializer(MapperConfig<?> config, Annotated annotated) {
            // ignore @JsonDeserialize on the model itself to avoid recursive use of this deserializer
            if (annotated.hasAnnotation(JsonDeserialize.class)) {
                return null;
            }
            return super.findDeserializer(config, annotated);
        }
    };

}
