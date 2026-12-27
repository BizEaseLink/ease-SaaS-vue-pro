package cn.iocoder.yudao.framework.common.util.json.databind;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * LocalDate 反序列化器：兼容 yyyy-MM-dd 字符串与历史 [yyyy,MM,dd] 数组
 */
public class LocalDateIsoDeserializer extends JsonDeserializer<LocalDate> {

    public static final LocalDateIsoDeserializer INSTANCE = new LocalDateIsoDeserializer();

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        if (p.currentToken() == JsonToken.START_ARRAY) {
            int year = 0;
            int month = 1;
            int day = 1;
            int index = 0;
            while (p.nextToken() != JsonToken.END_ARRAY) {
                int number = p.getIntValue();
                if (index == 0) {
                    year = number;
                } else if (index == 1) {
                    month = number;
                } else if (index == 2) {
                    day = number;
                }
                index++;
            }
            return LocalDate.of(year, month, day);
        }
        String text = p.getValueAsString();
        if (StrUtil.isBlank(text)) {
            return null;
        }
        text = text.trim();
        if (text.length() > 10) {
            text = text.substring(0, 10);
        }
        return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
    }

}
