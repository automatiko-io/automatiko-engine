package io.automatiko.engine.addons.process.management.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import io.automatiko.engine.api.workflow.ExportedProcessInstance;

public class JsonExportedProcessInstance extends ExportedProcessInstance<JsonNode> {

    private static ObjectMapper mapper = new ObjectMapper();
    private List<JsonExportedProcessInstance> subInstances = new ArrayList<JsonExportedProcessInstance>();

    public JsonExportedProcessInstance() {
        super(null, null, null);
    }

    @JsonCreator
    public JsonExportedProcessInstance(@JsonProperty("header") JsonNode header, @JsonProperty("instance") JsonNode instance,
            @JsonProperty("timers") JsonNode timers) {
        super(header, instance, timers);
    }

    public void setSubInstances(List<JsonExportedProcessInstance> subinstances) {
        this.subInstances.addAll(subinstances);
    }

    public List<JsonExportedProcessInstance> getSubInstances() {
        return subInstances;
    }

    @Schema(type = SchemaType.OBJECT, implementation = Map.class)
    @Override
    public JsonNode getHeader() {
        return super.getHeader();
    }

    @Schema(type = SchemaType.OBJECT, implementation = Map.class)
    @Override
    public JsonNode getInstance() {
        return super.getInstance();
    }

    @Schema(type = SchemaType.OBJECT, implementation = List.class)
    @Override
    public JsonNode getTimers() {
        return super.getTimers();
    }

    public static JsonExportedProcessInstance of(ExportedProcessInstance<String> instance) {
        try {
            ObjectNode header = (ObjectNode) mapper.readTree(instance.getHeader());

            ObjectNode content = (ObjectNode) mapper.readTree(instance.getInstance());

            ArrayNode timers = (ArrayNode) mapper.readTree(instance.getTimers());

            return new JsonExportedProcessInstance(header, content, timers);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static JsonExportedProcessInstance of(String content) {
        try {
            return mapper.readValue(content, JsonExportedProcessInstance.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Map<String, String>> convertTimers() {

        return mapper.convertValue(getTimers(), List.class);
    }

    @Override
    public byte[] data() {

        try {
            return mapper.writeValueAsBytes(this);
        } catch (JacksonException e) {
            throw new RuntimeException("Unable to serialize exported instance", e);
        }
    }
}
