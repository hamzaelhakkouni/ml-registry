package com.inpt.mlregistry.config;

import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class LocaleDateFormatter {

    private static final DateTimeFormatter FR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH);
    private static final DateTimeFormatter EN_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.ENGLISH);

    private static final DateTimeFormatter FR_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", Locale.FRENCH);
    private static final DateTimeFormatter EN_DATE_TIME = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm:ss a", Locale.ENGLISH);

    private LocaleDateFormatter() {
    }

    public static Locale currentLocale() {
        Locale locale = LocaleContextHolder.getLocale();
        if (locale != null && "en".equalsIgnoreCase(locale.getLanguage())) {
            return Locale.ENGLISH;
        }
        return Locale.FRENCH;
    }

    public static String formatDate(LocalDate date) {
        return formatDate(date, currentLocale());
    }

    public static String formatDate(LocalDate date, Locale locale) {
        if (date == null) {
            return null;
        }
        boolean isEnglish = locale != null && "en".equalsIgnoreCase(locale.getLanguage());
        return date.format(isEnglish ? EN_DATE : FR_DATE);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, currentLocale());
    }

    public static String formatDateTime(LocalDateTime dateTime, Locale locale) {
        if (dateTime == null) {
            return null;
        }
        boolean isEnglish = locale != null && "en".equalsIgnoreCase(locale.getLanguage());
        return dateTime.format(isEnglish ? EN_DATE_TIME : FR_DATE_TIME);
    }
}
