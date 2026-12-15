package ${package};

import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

import io.fabric8.kubernetes.api.model.KubernetesResource;

@JsonDeserialize(using = ValueDeserializer.None.class)
public class ${classNameOfStatus} implements KubernetesResource {

   
}
