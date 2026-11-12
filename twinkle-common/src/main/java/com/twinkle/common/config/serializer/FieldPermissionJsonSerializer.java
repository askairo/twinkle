package com.twinkle.common.config.serializer;

import com.twinkle.common.annotation.field.JsonFieldPermission;
import com.twinkle.common.security.spi.DefaultFieldPermissionGate;
import com.twinkle.common.security.spi.FieldPermissionGate;
import com.twinkle.common.utils.spring.SpringUtils;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * 字段权限序列化器。权限判定委托 {@link FieldPermissionGate}，避免在序列化器内耦合 Sys* 细节。
 *
 * @author twinkle
 */
public class FieldPermissionJsonSerializer extends ValueSerializer<Object> {

  private String fieldKey;

  public FieldPermissionJsonSerializer() {}

  public FieldPermissionJsonSerializer(String fieldKey) {
    this.fieldKey = fieldKey;
  }

  /**
   * Applies column permission and owner visibility before writing a field.
   *
   * @param value original field value
   * @param gen Jackson 3 output generator
   * @param serializers active serialization context
   */
  @Override
  public void serialize(Object value, JsonGenerator gen, SerializationContext serializers) {
    FieldPermissionGate gate = resolveGate();
    if (gate != null
        && !gate.isAdmin()
        && fieldKey != null
        && !gate.columnPermissions().contains(fieldKey)
        && !gate.hasOwnerPermission(gen.currentValue())) {
      gen.writeString(gate.maskValue());
    } else {
      gen.writePOJO(value);
    }
  }

  /**
   * Resolves the field permission key without changing the shared serializer.
   *
   * @param prov active serialization context
   * @param property annotated property, or null at the root
   * @return property-local serializer
   */
  @Override
  public ValueSerializer<?> createContextual(SerializationContext prov, BeanProperty property) {
    if (property == null) return this;
    JsonFieldPermission anno = property.getAnnotation(JsonFieldPermission.class);
    if (anno != null) {
      return new FieldPermissionJsonSerializer(anno.value());
    }
    return prov.findPrimaryPropertySerializer(property.getType(), property);
  }

  private FieldPermissionGate resolveGate() {
    try {
      return SpringUtils.getBean(FieldPermissionGate.class);
    } catch (Exception ignored) {
      return new DefaultFieldPermissionGate();
    }
  }
}
