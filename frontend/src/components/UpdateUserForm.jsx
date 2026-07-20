// Minimal form for editing the current user details.
import { useId, useState } from "react";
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

function buildFormValues(user) {
  return {
    firstName: user.firstName ?? "",
    lastName: user.lastName ?? "",
    language: user.language ?? "",
    imageId: extractPositiveIntegerFromLink(user.links?.Image) ?? "",
  };
}

function UpdateUserForm({ initialValues, onSubmit, isSubmitting, isEditing, onEditingChange, submitError, onChangeWhileError, isCurrentUser = true }) {
  const { t } = useTranslation();
  const fileInputId = useId();
  const [values, setValues] = useState(() => buildFormValues(initialValues));
  const [savedValues, setSavedValues] = useState(() => buildFormValues(initialValues));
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
    if (!isEditing) return;

    const file = event.target.files[0];
    if (file) {
      setSelectedFile(file);
      setUploadError(null);
      onChangeWhileError?.();
    }
  }

  async function handleUploadImage() {
    if (!isEditing || !selectedFile) return;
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
    if (!isEditing) return;

    const errors = validate(values);

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    setFieldErrors({});
    const updatedUser = await onSubmit(buildPayload(values));
    const nextValues = updatedUser ? buildFormValues(updatedUser) : values;
    setValues(nextValues);
    setSavedValues(nextValues);
    setSelectedFile(null);
    setUploadError(null);
    onEditingChange(false);
  }

  function handleCancelEdit() {
    setValues(savedValues);
    setSelectedFile(null);
    setUploadError(null);
    setFieldErrors({});
    onEditingChange(false);
    onChangeWhileError?.();
  }

  if (!isCurrentUser) {
    return (
      <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "16px" }}>
        <div>
          <span className="uk-form-label" style={{ fontWeight: "bold" }}>{t("userUpdate.firstName.label")}</span>
          <p style={{ margin: "8px 0 0 0", padding: "8px 12px", background: "transparent", color: "var(--color-text-strong)" }}>
            {values.firstName}
          </p>
        </div>

        <div>
          <span className="uk-form-label" style={{ fontWeight: "bold" }}>{t("userUpdate.lastName.label")}</span>
          <p style={{ margin: "8px 0 0 0", padding: "8px 12px", background: "transparent", color: "var(--color-text-strong)" }}>
            {values.lastName}
          </p>
        </div>

        <div style={{ gridColumn: "1 / -1" }}>
          <span className="uk-form-label" style={{ fontWeight: "bold" }}>{t("userUpdate.language.label")}</span>
          <p style={{ margin: "8px 0 0 0", padding: "8px 12px", background: "transparent", color: "var(--color-text-strong)" }}>
            {t(`language.${values.language}`)}
          </p>
        </div>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit}>
      <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "16px" }}>
        <div>
          <label className="uk-form-label" htmlFor="firstName">{t("userUpdate.firstName.label")}</label>
          <input
            id="firstName"
            type="text"
            name="firstName"
            value={values.firstName}
            onChange={handleChange}
            readOnly={!isEditing}
            placeholder={t("userUpdate.firstName.placeholder")}
            className="profile-field"
            style={{ width: "100%", marginTop: "4px" }}
          />
          {fieldErrors.firstName ? <span className="form-error-text">{t(fieldErrors.firstName)}</span> : null}
        </div>

        <div>
          <label className="uk-form-label" htmlFor="lastName">{t("userUpdate.lastName.label")}</label>
          <input
            id="lastName"
            type="text"
            name="lastName"
            value={values.lastName}
            onChange={handleChange}
            readOnly={!isEditing}
            placeholder={t("userUpdate.lastName.placeholder")}
            className="profile-field"
            style={{ width: "100%", marginTop: "4px" }}
          />
          {fieldErrors.lastName ? <span className="form-error-text">{t(fieldErrors.lastName)}</span> : null}
        </div>

        <div style={{ gridColumn: "1 / -1" }}>
          <label className="uk-form-label" htmlFor="language">{t("userUpdate.language.label")}</label>
          <select
            id="language"
            className="select-input profile-field"
            name="language"
            value={values.language}
            onChange={handleChange}
            disabled={!isEditing}
            style={{ width: "100%", marginTop: "4px" }}
          >
            {SUPPORTED_LANGUAGES.map((language) => (
              <option key={language} value={language}>{t(`language.${language}`)}</option>
            ))}
          </select>
          {fieldErrors.language ? <span className="form-error-text">{t(fieldErrors.language)}</span> : null}
        </div>

        {isEditing ? (
          <div style={{ gridColumn: "1 / -1" }}>
            <label className="uk-form-label">{t("userUpdate.avatar.label")}</label>
            <div style={{ display: "flex", alignItems: "center", gap: "12px", marginTop: "8px", flexWrap: "wrap" }}>
              {values.imageId ? (
                <div className="user-update-avatar-preview" style={{ width: "60px", height: "60px" }}>
                  <RawImage
                    imageId={Number(values.imageId)}
                    alt={t("userUpdate.avatar.previewAlt")}
                    style={{ width: "100%", height: "100%", objectFit: "cover" }}
                  />
                </div>
              ) : (
                <div className="user-update-avatar-empty" style={{ width: "60px", height: "60px", fontSize: "0.7rem" }}>
                  {t("userUpdate.avatar.noImage")}
                </div>
              )}
              <input
                id={fileInputId}
                className="user-update-avatar-file-input"
                type="file"
                accept="image/png, image/jpeg, image/jpg"
                onChange={handleFileChange}
                disabled={uploadImageMutation.isPending}
              />
              <label className="button-secondary user-update-avatar-file-button" htmlFor={fileInputId} style={{ minHeight: "32px", padding: "0.3rem 0.7rem", fontSize: "0.82rem" }}>
                {t("userUpdate.avatar.chooseFile")}
              </label>
              <span style={{ fontSize: "0.85rem", color: "#576ca8" }}>
                {selectedFile?.name ?? t("userUpdate.avatar.noFileSelected")}
              </span>
              {selectedFile ? (
                <button
                  type="button"
                  className="button-secondary"
                  style={{ minHeight: "32px", padding: "0.3rem 0.7rem", fontSize: "0.82rem" }}
                  onClick={handleUploadImage}
                  disabled={uploadImageMutation.isPending}
                >
                  {uploadImageMutation.isPending ? t("userUpdate.avatar.uploading") : t("userUpdate.avatar.uploadAction")}
                </button>
              ) : null}
            </div>
            {uploadError ? <span className="form-error-text">{uploadError.message ?? t(uploadError.key, uploadError.values)}</span> : null}
          </div>
        ) : null}
      </div>

      {submitError ? <div className="status-panel status-panel--error" style={{ marginTop: "16px" }}>{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}

      {isEditing ? (
        <div style={{ display: "flex", gap: "10px", marginTop: "20px" }}>
          <button className="filter-button filter-button-primary" type="submit" disabled={isSubmitting}>
            {isSubmitting ? t("userUpdate.submit.loading") : t("userUpdate.submit.default")}
          </button>
          <button className="filter-button filter-button-secondary" type="button" onClick={handleCancelEdit} disabled={isSubmitting}>
            {t("userUpdate.cancel")}
          </button>
        </div>
      ) : null}
    </form>
  );
}

export default UpdateUserForm;
