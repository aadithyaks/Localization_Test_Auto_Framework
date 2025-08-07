package com.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Utility class for managing locale configurations
 */
public class LocaleManager {
    private static final Logger logger = LogManager.getLogger(LocaleManager.class);
    private static LocaleManager instance;
    private List<Locale> supportedLocales;

    private LocaleManager() {
        loadLocales();
    }

    public static LocaleManager getInstance() {
        if (instance == null) {
            synchronized (LocaleManager.class) {
                if (instance == null) {
                    instance = new LocaleManager();
                }
            }
        }
        return instance;
    }

    /**
     * Load locales from JSON configuration file
     */
    private void loadLocales() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("locales/locales.json");
            if (inputStream == null) {
                throw new RuntimeException("Locales configuration file not found");
            }
            
            Map<String, Object> localeData = mapper.readValue(inputStream, new TypeReference<Map<String, Object>>() {});
            supportedLocales = mapper.convertValue(localeData.get("locales"), new TypeReference<List<Locale>>() {});
            
            logger.info("Loaded {} supported locales", supportedLocales.size());
        } catch (IOException e) {
            logger.error("Failed to load locale configurations", e);
            throw new RuntimeException("Failed to load locale configurations", e);
        }
    }

    /**
     * Get all supported locales
     */
    public List<Locale> getSupportedLocales() {
        return supportedLocales;
    }

    /**
     * Get locale by code
     */
    public Optional<Locale> getLocaleByCode(String code) {
        return supportedLocales.stream()
                .filter(locale -> locale.getCode().equalsIgnoreCase(code))
                .findFirst();
    }

    /**
     * Get locale by language and country
     */
    public Optional<Locale> getLocaleByLanguageAndCountry(String language, String country) {
        return supportedLocales.stream()
                .filter(locale -> locale.getLanguage().equalsIgnoreCase(language) 
                         && locale.getCountry().equalsIgnoreCase(country))
                .findFirst();
    }

    /**
     * Get default locale (en-us)
     */
    public Locale getDefaultLocale() {
        return getLocaleByCode("en-us")
                .orElseThrow(() -> new RuntimeException("Default locale not found"));
    }

    /**
     * Get locales by language
     */
    public List<Locale> getLocalesByLanguage(String language) {
        return supportedLocales.stream()
                .filter(locale -> locale.getLanguage().equalsIgnoreCase(language))
                .toList();
    }

    /**
     * Validate if locale is supported
     */
    public boolean isLocaleSupported(String localeCode) {
        return getLocaleByCode(localeCode).isPresent();
    }

    /**
     * Get locale codes as array (useful for TestNG data providers)
     */
    public String[] getLocaleCodesArray() {
        return supportedLocales.stream()
                .map(Locale::getCode)
                .toArray(String[]::new);
    }

    /**
     * Get European locales
     */
    public List<Locale> getEuropeanLocales() {
        return supportedLocales.stream()
                .filter(locale -> locale.getCurrency().equals("EUR"))
                .toList();
    }

    /**
     * Locale data class
     */
    public static class Locale {
        private String code;
        private String name;
        private String language;
        private String country;
        private String currency;
        private String dateFormat;
        private String url;
        private String timezone;

        // Constructors
        public Locale() {}

        public Locale(String code, String name, String language, String country, 
                     String currency, String dateFormat, String url, String timezone) {
            this.code = code;
            this.name = name;
            this.language = language;
            this.country = country;
            this.currency = currency;
            this.dateFormat = dateFormat;
            this.url = url;
            this.timezone = timezone;
        }

        // Getters and Setters
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }

        public String getDateFormat() { return dateFormat; }
        public void setDateFormat(String dateFormat) { this.dateFormat = dateFormat; }

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }

        public String getTimezone() { return timezone; }
        public void setTimezone(String timezone) { this.timezone = timezone; }

        @Override
        public String toString() {
            return String.format("Locale{code='%s', name='%s', language='%s', country='%s', currency='%s'}", 
                               code, name, language, country, currency);
        }
    }
}