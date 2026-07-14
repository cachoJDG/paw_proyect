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

function UpdateUserForm({ initialValues, onSubmit, isSubmitting, isEditing, onEditingChange, submitError, onChangeWhileError }) {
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

  return (
    <form className="create-session-form" onSubmit={handleSubmit}>
      <div className="create-session-form__grid">
        <div className="field create-session-form__field--wide user-update-avatar-field">
          <span className="field__label">{t("userUpdate.avatar.label")}</span>
          <div className="user-update-avatar-row">
            {values.imageId ? (
              <div className="user-update-avatar-preview">
                <RawImage
                  imageId={Number(values.imageId)}
                  alt={t("userUpdate.avatar.previewAlt")}
                  style={{ width: "100%", height: "100%", objectFit: "cover" }}
                />
              </div>
            ) : (
              <div className="user-update-avatar-empty">
                {t("userUpdate.avatar.noImage")}
              </div>
            )}
            {isEditing ? (
              <div className="user-update-avatar-controls">
                <input
                  id={fileInputId}
                  className="user-update-avatar-file-input"
                  type="file"
                  accept="image/png, image/jpeg, image/jpg"
                  onChange={handleFileChange}
                  disabled={uploadImageMutation.isPending}
                />
                <div className="user-update-avatar-file-picker">
                  <label className="button-secondary user-update-avatar-file-button" htmlFor={fileInputId}>
                    {t("userUpdate.avatar.chooseFile")}
                  </label>
                  <span className="user-update-avatar-file-name">
                    {selectedFile?.name ?? t("userUpdate.avatar.noFileSelected")}
                  </span>
                </div>
                {selectedFile ? (
                  <button
                    type="button"
                    className="button-secondary"
                    style={{ minHeight: "36px", padding: "0.4rem 0.8rem", fontSize: "0.85rem", width: "fit-content" }}
                    onClick={handleUploadImage}
                    disabled={uploadImageMutation.isPending}
                  >
                    {uploadImageMutation.isPending ? t("userUpdate.avatar.uploading") : t("userUpdate.avatar.uploadAction")}
                  </button>
                ) : null}
              </div>
            ) : null}
          </div>
          {uploadError ? <span className="form-error-text">{uploadError.message ?? t(uploadError.key, uploadError.values)}</span> : null}
        </div>

        <label className="field user-update-identity-field">
          <span className="field__label">{t("userUpdate.firstName.label")}</span>
          <input
            type="text"
            name="firstName"
            value={values.firstName}
            onChange={handleChange}
            readOnly={!isEditing}
            placeholder={t("userUpdate.firstName.placeholder")}
          />
          {fieldErrors.firstName ? <span className="form-error-text">{t(fieldErrors.firstName)}</span> : null}
        </label>

        <label className="field user-update-identity-field">
          <span className="field__label">{t("userUpdate.lastName.label")}</span>
          <input
            type="text"
            name="lastName"
            value={values.lastName}
            onChange={handleChange}
            readOnly={!isEditing}
            placeholder={t("userUpdate.lastName.placeholder")}
          />
          {fieldErrors.lastName ? <span className="form-error-text">{t(fieldErrors.lastName)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide user-update-language-field">
          <span className="field__label">{t("userUpdate.language.label")}</span>
          <select className="select-input" name="language" value={values.language} onChange={handleChange} disabled={!isEditing}>
            {SUPPORTED_LANGUAGES.map((language) => (
              <option key={language} value={language}>{t(`language.${language}`)}</option>
            ))}
          </select>
          {fieldErrors.language ? <span className="form-error-text">{t(fieldErrors.language)}</span> : null}
        </label>
      </div>

      {submitError ? <div className="status-panel status-panel--error">{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}

      {isEditing ? (
        <div className="actions create-session-form__actions">
          <button className="button-primary" type="submit" disabled={isSubmitting}>
            {isSubmitting ? t("userUpdate.submit.loading") : t("userUpdate.submit.default")}
          </button>
          <button className="button-secondary" type="button" onClick={handleCancelEdit} disabled={isSubmitting}>
            {t("userUpdate.cancel")}
          </button>
        </div>
      ) : null}
    </form>
  );
}

export default UpdateUserForm;
