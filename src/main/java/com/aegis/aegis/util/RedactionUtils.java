package com.aegis.aegis.util;
import java.util.regex.Pattern;

/**
 * Small utility that redacts PAN-like sequences (13-19 digits) and emails.
 */
public class RedactionUtils {
    private static final Pattern PAN_PATTERN = Pattern.compile("\\b\\d{13,19}\\b");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("([a-zA-Z0-9._%+-])([a-zA-Z0-9._%+-]*?)@([a-zA-Z0-9.-]+)\\.[a-zA-Z]{2,}");

    public static String redact(String input) {
        if (input == null) return null;
        String step1 = PAN_PATTERN.matcher(input).replaceAll("****REDACTED****");
        String step2 = EMAIL_PATTERN.matcher(step1).replaceAll(m -> {
            String s = m.group(1) + "***@***." + "com"; // simple mask
            return s;
        });
        return step2;
    }
}

