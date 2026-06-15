// Small language toggle for the current UI locale.
import { useTranslation } from "react-i18next";
import { FALLBACK_LANGUAGE, SUPPORTED_LANGUAGES } from "../constants/i18n";

function LanguageSwitcher() {
  const { i18n, t } = useTranslation();
  const currentLanguage = i18n.resolvedLanguage?.startsWith("es") ? "es" : FALLBACK_LANGUAGE;

  return (
    <div className="language-switcher" aria-label="Language switcher">
      {SUPPORTED_LANGUAGES.map((language) => (
        <button
          key={language}
          type="button"
          className={`language-switcher__button${currentLanguage === language ? " language-switcher__button--active" : ""}`}
          onClick={() => i18n.changeLanguage(language)}
        >
          {t(`language.${language}`)}
        </button>
      ))}
    </div>
  );
}

export default LanguageSwitcher;
