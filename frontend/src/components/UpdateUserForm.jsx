// Minimal form for editing the current user details.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { SUPPORTED_LANGUAGES } from "../constants/i18n";
import RawImage from "./RawImage";
import { useUploadImageMutation } from "../hooks/useUploadImageMutation";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";

function buildPayload(values) {
  return {
    firstName: values.firstName.trim(),
    lastName: values.lastName.trim(),
    language: values.language,
    imageId: values.imageId ? Number(values.imageId) : null,
  };
}

function validate(values) {
  const errors = {};

  if (!values.firstName.trim()) errors.firstName = "errors.userUpdate.firstNameRequired";
  if (!values.lastName.trim()) errors.lastName = "errors.userUpdate.lastNameRequired";
  if (!values.language) errors.language = "errors.userUpdate.languageRequired";

  return errors;
}

function UpdateUserForm({ initialValues, onSubmit, onCancel, isSubmitting, submitError, onChangeWhileError }) {
  const { t } = useTranslation();
  const [values, setValues] = useState({
    firstName: initialValues.firstName ?? "",
    lastName: initialValues.lastName ?? "",
    language: initialValues.language ?? "",
    imageId: extractPositiveIntegerFromLink(initialValues.links?.Image) ?? "",
  });
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploadError, setUploadError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const uploadImageMutation = useUploadImageMutation();

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));

    if (fieldErrors[name]) {
      setFieldErrors((current) => {
        const next = { ...current };
        delete next[name];
        return next;
      });
    }

    onChangeWhileError?.();
  }

  function handleFileChange(event) {
    const file = event.target.files[0];
    if (file) {
      setSelectedFile(file);
      setUploadError(null);
      onChangeWhileError?.();
    }
  }

  async function handleUploadImage() {
    if (!selectedFile) return;
    setUploadError(null);

    try {
      const response = await uploadImageMutation.mutateAsync({ file: selectedFile });
      if (response && response.imageId) {
        setValues((current) => ({ ...current, imageId: String(response.imageId) }));
        setSelectedFile(null);
      } else {
        setUploadError({ key: "errors.imageUpload.requestFailed" });
      }
    } catch (err) {
      setUploadError(err?.key ? err : { key: "errors.imageUpload.network" });
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const errors = validate(values);

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    setFieldErrors({});
    await onSubmit(buildPayload(values));
  }

  return (
    <form className="create-session-form" onSubmit={handleSubmit}>
      <div className="create-session-form__grid">
        <label className="field">
          <span className="field__label">{t("userUpdate.firstName.label")}</span>
          <input
            type="text"
            name="firstName"
            value={values.firstName}
            onChange={handleChange}
            placeholder={t("userUpdate.firstName.placeholder")}
          />
          {fieldErrors.firstName ? <span className="form-error-text">{t(fieldErrors.firstName)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("userUpdate.lastName.label")}</span>
          <input
            type="text"
            name="lastName"
            value={values.lastName}
            onChange={handleChange}
            placeholder={t("userUpdate.lastName.placeholder")}
          />
          {fieldErrors.lastName ? <span className="form-error-text">{t(fieldErrors.lastName)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide">
          <span className="field__label">{t("userUpdate.language.label")}</span>
          <select className="select-input" name="language" value={values.language} onChange={handleChange}>
            <option value="">{t("userUpdate.language.placeholder")}</option>
            {SUPPORTED_LANGUAGES.map((language) => (
              <option key={language} value={language}>{t(`language.${language}`)}</option>
            ))}
          </select>
          {fieldErrors.language ? <span className="form-error-text">{t(fieldErrors.language)}</span> : null}
        </label>

        <div className="field create-session-form__field--wide">
          <span className="field__label">{t("userUpdate.avatar.label", { defaultValue: "Foto de perfil" })}</span>
          <div style={{ display: "flex", gap: "1.5rem", alignItems: "center", flexWrap: "wrap", marginTop: "0.5rem" }}>
            {values.imageId ? (
              <div style={{ position: "relative", width: "96px", height: "96px", borderRadius: "50%", overflow: "hidden", border: "2px solid var(--color-border)" }}>
                <RawImage
                  imageId={Number(values.imageId)}
                  alt="Profile preview"
                  style={{ width: "100%", height: "100%", objectFit: "cover" }}
                />
              </div>
            ) : (
              <div style={{ width: "96px", height: "96px", borderRadius: "50%", background: "var(--color-surface-accent)", display: "grid", placeItems: "center", border: "2px dashed var(--color-border)", color: "var(--color-text-muted)", fontSize: "0.8rem" }}>
                {t("userUpdate.avatar.noImage", { defaultValue: "Sin foto" })}
              </div>
            )}
            <div style={{ display: "flex", flexDirection: "column", gap: "0.5rem" }}>
              <input
                type="file"
                accept="image/png, image/jpeg, image/jpg"
                onChange={handleFileChange}
                disabled={uploadImageMutation.isPending}
              />
              {selectedFile && (
                <button
                  type="button"
                  className="button-secondary"
                  style={{ minHeight: "36px", padding: "0.4rem 0.8rem", fontSize: "0.85rem", width: "fit-content" }}
                  onClick={handleUploadImage}
                  disabled={uploadImageMutation.isPending}
                >
                  {uploadImageMutation.isPending ? t("userUpdate.avatar.uploading", { defaultValue: "Subiendo..." }) : t("userUpdate.avatar.uploadAction", { defaultValue: "Subir imagen" })}
                </button>
              )}
            </div>
          </div>
          {uploadError ? <span className="form-error-text">{uploadError.message ?? t(uploadError.key, uploadError.values)}</span> : null}
        </div>
      </div>

      {submitError ? <div className="status-panel status-panel--error">{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}

      <div className="actions create-session-form__actions">
        <button className="button-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? t("userUpdate.submit.loading") : t("userUpdate.submit.default")}
        </button>
        <button className="button-secondary" type="button" onClick={onCancel} disabled={isSubmitting}>
          {t("userUpdate.cancel")}
        </button>
      </div>
    </form>
  );
}

export default UpdateUserForm;
