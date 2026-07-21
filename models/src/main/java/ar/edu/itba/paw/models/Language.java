package ar.edu.itba.paw.models;

public enum Language {
    ENGLISH("en"),
    SPANISH("es");

    private final String languageCode;

    Language(String languageCode) {
        this.languageCode = languageCode;
    }

    public String getLanguageCode() {
        return languageCode;
    }
}
