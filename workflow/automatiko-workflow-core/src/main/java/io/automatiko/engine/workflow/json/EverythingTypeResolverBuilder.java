package io.automatiko.engine.workflow.json;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;
import tools.jackson.databind.jsontype.impl.DefaultTypeResolverBuilder;

/**
 * Default typing that includes type information for all non primitive types, same as
 * <code>ObjectMapper.DefaultTyping.EVERYTHING</code> from Jackson 2 that was removed in Jackson 3.
 * It keeps the format of data stored by earlier versions of Automatiko (persistence, indexes) readable
 * and makes newly written data compatible with it.
 */
public class EverythingTypeResolverBuilder extends DefaultTypeResolverBuilder {

    private static final long serialVersionUID = 4383453569339282637L;

    public EverythingTypeResolverBuilder(PolymorphicTypeValidator subtypeValidator, JsonTypeInfo.As includeAs) {
        super(subtypeValidator, DefaultTyping.NON_FINAL_AND_ENUMS, includeAs);
    }

    protected EverythingTypeResolverBuilder(EverythingTypeResolverBuilder base, Class<?> defaultImpl) {
        super(base, defaultImpl);
    }

    @Override
    public DefaultTypeResolverBuilder withDefaultImpl(Class<?> defaultImpl) {
        if (_defaultImpl == defaultImpl) {
            return this;
        }
        return new EverythingTypeResolverBuilder(this, defaultImpl);
    }

    @Override
    public boolean useForType(JavaType type) {
        return !type.isPrimitive();
    }
}
