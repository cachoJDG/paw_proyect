// Configures i18n resources and language detection.
import i18n from "i18next";
import LanguageDetector from "i18next-browser-languagedetector";
import { initReactI18next } from "react-i18next";
import { FALLBACK_LANGUAGE, LANGUAGE_QUERY_PARAM, SUPPORTED_LANGUAGES } from "./constants/i18n";
import englishTranslations from "./locale/en.json";
import spanishTranslations from "./locale/es.json";

const resources = {
  en: {
    translation: englishTranslations,
  },
  es: {
    translation: spanishTranslations,
  },
};

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    detection: {
      order: ["querystring", "navigator"],
      lookupQuerystring: LANGUAGE_QUERY_PARAM,
    },
    resources,
    fallbackLng: FALLBACK_LANGUAGE,
    interpolation: {
      escapeValue: false,
    },
  });

// Maps the active UI locale (e.g. "es-AR") to a language code the API
// understands, so the backend can translate exception messages via
// content negotiation. Falls back to the default language when unsupported.
export function resolveApiLanguage() {
  const active = i18n.resolvedLanguage ?? i18n.language ?? FALLBACK_LANGUAGE;
  const base = active.split("-")[0];
  return SUPPORTED_LANGUAGES.includes(base) ? base : FALLBACK_LANGUAGE;
}

export default i18n;
