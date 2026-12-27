package cn.iocoder.yudao.framework.common.util.json.databind;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link LocalDateIsoSerializer} / {@link LocalDateIsoDeserializer} 的单元测试
 */
public class LocalDateIsoSerializerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    static {
        SimpleModule module = new SimpleModule();
        module.addSerializer(LocalDate.class, LocalDateIsoSerializer.INSTANCE);
        module.addDeserializer(LocalDate.class, LocalDateIsoDeserializer.INSTANCE);
        MAPPER.registerModule(module);
    }

    @Test
    public void testSerializeIsoString() throws Exception {
        assertEquals("\"2026-12-14\"", MAPPER.writeValueAsString(LocalDate.of(2026, 12, 14)));
    }

    @Test
    public void testDeserializeIsoString() throws Exception {
        assertEquals(LocalDate.of(2026, 12, 14), MAPPER.readValue("\"2026-12-14\"", LocalDate.class));
    }

    @Test
    public void testDeserializeLegacyArray() throws Exception {
        assertEquals(LocalDate.of(2026, 12, 14), MAPPER.readValue("[2026,12,14]", LocalDate.class));
    }

}
