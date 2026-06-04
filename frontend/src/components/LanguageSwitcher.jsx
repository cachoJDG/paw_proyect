import { useTranslation } from "react-i18next";

const LANGUAGES = ["es", "en"];

function LanguageSwitcher() {
  const { i18n, t } = useTranslation();
  const currentLanguage = i18n.resolvedLanguage?.startsWith("es") ? "es" : "en";

  return (
    <div className="language-switcher" aria-label="Language switcher">
      {LANGUAGES.map((language) => (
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
