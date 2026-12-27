package cn.iocoder.yudao.framework.common.util.json.databind;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LocalDate 序列化器：始终输出 yyyy-MM-dd 字符串，避免受 write-dates-as-timestamps 影响变成 [yyyy,MM,dd] 数组
 */
@Slf4j
public class LocalDateIsoSerializer extends JsonSerializer<LocalDate> {

    public static final LocalDateIsoSerializer INSTANCE = new LocalDateIsoSerializer();

    private static final Map<Class<?>, Map<String, Field>> FIELD_CACHE = new ConcurrentHashMap<>();

    @Override
    public void serialize(LocalDate value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        String fieldName = gen.getOutputContext().getCurrentName();
        if (fieldName != null) {
            Object currentValue = gen.getOutputContext().getCurrentValue();
            if (currentValue != null) {
                Map<String, Field> fieldMap = FIELD_CACHE.computeIfAbsent(currentValue.getClass(), this::buildFieldMap);
                Field field = fieldMap.get(fieldName);
                if (field != null && field.isAnnotationPresent(JsonFormat.class)) {
                    JsonFormat jsonFormat = field.getAnnotation(JsonFormat.class);
                    if (StrUtil.isNotBlank(jsonFormat.pattern())) {
                        try {
                            gen.writeString(DateTimeFormatter.ofPattern(jsonFormat.pattern()).format(value));
                            return;
                        } catch (Exception ex) {
                            log.warn("[serialize][({}#{}) 使用 JsonFormat pattern 失败，使用默认 yyyy-MM-dd]",
                                    currentValue.getClass().getName(), fieldName, ex);
                        }
                    }
                }
            }
        }
        gen.writeString(value.format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    private Map<String, Field> buildFieldMap(Class<?> clazz) {
        Map<String, Field> fieldMap = new HashMap<>();
        for (Field field : ReflectUtil.getFields(clazz)) {
            String fieldName = field.getName();
            JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
            if (jsonProperty != null && StrUtil.isNotBlank(jsonProperty.value())) {
                fieldName = jsonProperty.value();
            }
            fieldMap.put(fieldName, field);
        }
        return fieldMap;
    }

}
