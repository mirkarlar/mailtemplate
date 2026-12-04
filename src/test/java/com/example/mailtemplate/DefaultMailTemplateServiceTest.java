package com.example.mailtemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DefaultMailTemplateServiceTest {
    private final MailTemplateService service = new DefaultMailTemplateService();

    @Test
    void rendersRepeatedAndNonStringValues() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "Ada");
        variables.put("count", 2);

        assertEquals("Hello Ada!\nAda has 2 messages.",
                service.render("Hello ${name}!\n${name} has ${count} messages.", variables));
    }

    @Test
    void rejectsMissingAndNullValues() {
        assertThrows(IllegalArgumentException.class,
                () -> service.render("Hello ${name}", Collections.emptyMap()));
        assertThrows(IllegalArgumentException.class,
                () -> service.render("Hello ${name}", Collections.singletonMap("name", null)));
    }

    @Test
    void doesNotInterpretValuesAsTemplates() {
        assertEquals("${other}", service.render("${name}",
                Collections.singletonMap("name", "${other}")));
    }

    @Test
    void supportsLiteralPlaceholdersAndPlainText() {
        assertEquals("Literal ${name}\nNo replacement", service.render(
                "Literal $${name}\nNo replacement", Collections.emptyMap()));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> service.render(null, Collections.emptyMap()));
        assertThrows(NullPointerException.class, () -> service.render("text", null));
    }

    @Test
    void enforcesTemplateLengthBoundary() {
        String limit = String.join("", Collections.nCopies(65536, "a"));
        assertEquals(limit, service.render(limit, Collections.emptyMap()));
        assertThrows(IllegalArgumentException.class,
                () -> service.render(limit + "a", Collections.emptyMap()));
    }

    @Test
    void enforcesRenderedValueLengthBoundary() {
        String limit = String.join("", Collections.nCopies(256, "a"));
        assertEquals(limit, service.render("${value}", Collections.singletonMap("value", limit)));
        assertThrows(IllegalArgumentException.class,
                () -> service.render("${value}", Collections.singletonMap("value", limit + "a")));
        assertEquals("plain", service.render("plain", Collections.singletonMap("unused", limit + "a")));
    }
}