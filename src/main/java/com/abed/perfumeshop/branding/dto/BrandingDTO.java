package com.abed.perfumeshop.branding.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class BrandingDTO {

    private String name;
    private Map<String, String> translatedName;
    private String tagline;
    private Map<String, String> translatedTagline;
    private String logoUrl;
    private String faviconUrl;
    private Colors colors;
    private Contact contact;
    private Social social;
    private Seo seo;

    @Data
    @Builder
    public static class Colors {
        private String primary;
        private String primaryContrast;
        private String secondary;
        private String accent;
        private String background;
        private String surface;
        private String text;
        private String textMuted;
        private String border;
        private String primaryDark;
        private String lightBackground;
    }

    @Data
    @Builder
    public static class Contact {
        private String email;
        private String phone;
        private String address;
        private Map<String, String> translatedAddress;
    }

    @Data
    @Builder
    public static class Social {
        private String facebook;
        private String instagram;
        private String whatsapp;
    }

    @Data
    @Builder
    public static class Seo {
        private String title;
        private Map<String, String> translatedTitle;
        private String description;
        private Map<String, String> translatedDescription;
        private String ogImage;
    }
}
