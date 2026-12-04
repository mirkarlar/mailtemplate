package com.example.mailtemplate;

import java.util.Map;
import java.util.Objects;
import org.apache.commons.text.StringSubstitutor;
import org.apache.commons.text.lookup.StringLookup;

/** Stateless implementation suitable for reuse across threads. */
public final class DefaultMailTemplateService implements MailTemplateService {
    public static final int MAX_TEMPLATE_LENGTH = 65536;
    public static final int MAX_VARIABLE_LENGTH = 256;

    @Override
    public String render(String template, Map<String, ?> variables) {
        Objects.requireNonNull(template, "template");
        Objects.requireNonNull(variables, "variables");
        if (template.length() > MAX_TEMPLATE_LENGTH) {
            throw new IllegalArgumentException("Template exceeds maximum length of " + MAX_TEMPLATE_LENGTH);
        }

        StringSubstitutor substitutor = new StringSubstitutor((StringLookup) name -> {
            Object value = variables.get(name);
            String text = value == null ? null : value.toString();
            if (text != null && text.length() > MAX_VARIABLE_LENGTH) {
                throw new IllegalArgumentException("Variable '" + name + "' exceeds maximum length of "
                        + MAX_VARIABLE_LENGTH);
            }
            return text;
        });
        substitutor.setEnableUndefinedVariableException(true);
        substitutor.setDisableSubstitutionInValues(true);
        substitutor.setValueDelimiterMatcher(null);
        return substitutor.replace(template);
    }
}