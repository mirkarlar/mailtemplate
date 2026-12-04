package com.example.mailtemplate;

import java.util.Map;

/** Renders plain-text mail bodies from templates and named values. */
public interface MailTemplateService {
    /**
     * Replaces ${name} placeholders with their corresponding values.
     *
     * @throws IllegalArgumentException if a placeholder has no non-null value or a length limit is exceeded
     * @throws NullPointerException if the template or variables map is null
     */
    String render(String template, Map<String, ?> variables);
}