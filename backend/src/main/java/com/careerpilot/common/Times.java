package com.careerpilot.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Times {

    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Times() {
    }

    public static String now() {
        return LocalDateTime.now().format(FMT);
    }

    public static LocalDateTime parse(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(text, FMT);
    }
}
