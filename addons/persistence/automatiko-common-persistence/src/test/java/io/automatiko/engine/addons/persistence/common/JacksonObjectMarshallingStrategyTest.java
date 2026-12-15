package io.automatiko.engine.addons.persistence.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/**
 * Verifies that data persisted by earlier versions of Automatiko (marshalled with Jackson 2 and
 * <code>DefaultTyping.EVERYTHING</code>) is still readable and is written in the same format.
 */
public class JacksonObjectMarshallingStrategyTest {

    private static final String PERSON = "{\"@class\":\"io.automatiko.engine.addons.persistence.common.JacksonObjectMarshallingStrategyTest$Person\","
            + "\"name\":\"John\",\"age\":33,\"id\":[\"java.lang.Long\",12345678901],\"born\":[\"java.time.LocalDate\",[1990,5,17]],"
            + "\"created\":[\"java.util.Date\",1700000000000],\"tags\":[\"java.util.ArrayList\",[\"a\",\"b\"]],"
            + "\"extra\":{\"@class\":\"java.util.LinkedHashMap\",\"k\":1},\"nick\":\"JJ\","
            + "\"any\":[\"java.time.OffsetDateTime\",1704157445.000000000]}";

    // written by Jackson 2.23 with the configuration used by JacksonObjectMarshallingStrategy before moving to Jackson 3
    private static final String JACKSON2_VARIABLES = "{\"@class\":\"java.util.LinkedHashMap\",\"person\":" + PERSON
            + ",\"count\":5,\"big\":[\"java.lang.Long\",9999999999],\"flag\":true,\"names\":[\"java.util.ArrayList\",[\"x\"]],"
            + "\"when\":[\"java.time.LocalDateTime\",[2025,3,4,5,6,7]],\"amount\":[\"java.math.BigDecimal\",12.50]}";

    private final JacksonObjectMarshallingStrategy strategy = new JacksonObjectMarshallingStrategy(null);

    @SuppressWarnings("unchecked")
    @Test
    public void testReadDataWrittenWithJackson2() throws Exception {
        Object result = strategy.unmarshal(null, null, null, JACKSON2_VARIABLES.getBytes(StandardCharsets.UTF_8),
                getClass().getClassLoader());

        Map<String, Object> variables = assertInstanceOf(Map.class, result);
        assertEquals(5, variables.get("count"));
        assertEquals(9999999999L, variables.get("big"));
        assertEquals(true, variables.get("flag"));
        assertEquals(List.of("x"), variables.get("names"));
        assertEquals(LocalDateTime.of(2025, 3, 4, 5, 6, 7), variables.get("when"));
        assertEquals(new BigDecimal("12.50"), variables.get("amount"));

        Person person = assertInstanceOf(Person.class, variables.get("person"));
        assertEquals("John", person.name);
        assertEquals(33, person.age);
        assertEquals(12345678901L, person.id);
        assertEquals(LocalDate.of(1990, 5, 17), person.born);
        assertEquals(new Date(1700000000000L), person.created);
        assertEquals(List.of("a", "b"), person.tags);
        assertEquals(Map.of("k", 1), person.extra);
        assertEquals(Optional.of("JJ"), person.nick);
        OffsetDateTime any = assertInstanceOf(OffsetDateTime.class, person.any);
        assertEquals(Instant.ofEpochSecond(1704157445L), any.toInstant());
    }

    @Test
    public void testWriteInJackson2Format() throws Exception {
        Object variables = strategy.unmarshal(null, null, null, JACKSON2_VARIABLES.getBytes(StandardCharsets.UTF_8),
                getClass().getClassLoader());

        byte[] written = strategy.marshal(null, null, variables);

        assertEquals(JACKSON2_VARIABLES, new String(written, StandardCharsets.UTF_8));
    }

    public static class Person {
        public String name;
        public int age;
        public Long id;
        public LocalDate born;
        public Date created;
        public List<String> tags;
        public Map<String, Object> extra;
        public Optional<String> nick = Optional.empty();
        public Object any;
    }
}
