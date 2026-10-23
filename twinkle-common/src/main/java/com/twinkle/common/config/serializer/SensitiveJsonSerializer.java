package com.twinkle.common.config.serializer;

import java.util.Objects;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.SerializationContext;
import com.twinkle.common.annotation.Sensitive;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.enums.DesensitizedType;
import com.twinkle.common.utils.SecurityUtils;

/**
 * 数据脱敏序列化过滤
 *
 * @author twinkle
 */
public class SensitiveJsonSerializer extends ValueSerializer<String>
{
    private DesensitizedType desensitizedType;

    /**
     * Writes a value using the current user's masking boundary.
     * @param value original field value
     * @param gen Jackson 3 output generator
     * @param serializers active serialization context
     */
    @Override
    public void serialize(String value, JsonGenerator gen, SerializationContext serializers)
    {
        if (desensitization())
        {
            gen.writeString(desensitizedType.desensitizer().apply(value));
        }
        else
        {
            gen.writeString(value);
        }
    }

    /**
     * Creates field-local state so cached serializers do not mix masking strategies.
     * @param prov active serialization context
     * @param property annotated property, or null for root values
     * @return serializer bound to this property
     */
    @Override
    public ValueSerializer<?> createContextual(SerializationContext prov, BeanProperty property)
    {
        if (property == null) return this;
        Sensitive annotation = property.getAnnotation(Sensitive.class);
        if (Objects.nonNull(annotation) && Objects.equals(String.class, property.getType().getRawClass()))
        {
            SensitiveJsonSerializer contextual = new SensitiveJsonSerializer();
            contextual.desensitizedType = annotation.desensitizedType();
            return contextual;
        }
        return prov.findPrimaryPropertySerializer(property.getType(), property);
    }

    /**
     * 是否需要脱敏处理
     */
    private boolean desensitization()
    {
        try
        {
            LoginUser securityUser = SecurityUtils.getLoginUser();
            // 管理员不脱敏
            return !securityUser.getUser().isAdmin();
        }
        catch (Exception e)
        {
            return true;
        }
    }
}

