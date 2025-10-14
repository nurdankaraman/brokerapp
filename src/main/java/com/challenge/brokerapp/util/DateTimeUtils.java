package com.challenge.brokerapp.util;

import java.time.*;

public final class DateTimeUtils {
    private DateTimeUtils() {
        throw new IllegalArgumentException("Utility class");
    }

    private static final ZoneId SYSTEM_ZONE = ZoneId.systemDefault();
    private static final ZoneOffset CURRENT_OFFSET = SYSTEM_ZONE.getRules().getOffset(Instant.now());

    public static OffsetDateTime toStartOfDayOffset(LocalDate date) {
        return date.atStartOfDay().atOffset(CURRENT_OFFSET);
    }

    public static OffsetDateTime toEndOfDayOffset(LocalDate date) {
        return date.atTime(23, 59, 59, 999_999_999).atOffset(CURRENT_OFFSET);
    }
}


