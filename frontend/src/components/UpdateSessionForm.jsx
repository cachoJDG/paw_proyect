// Page for editing an existing session.
import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import { LOCATIONS } from "../constants/domain";
import { useUploadImageMutation } from "../hooks/useUploadImageMutation";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import RawImage from "./RawImage";

function buildPayload(values) {
  return {
    groupName: values.groupName.trim(),
    description: values.description.trim(),
    location: values.location,
    maxPlayers: Number(values.maxPlayers),
    imageId: values.imageId ? Number(values.imageId) : null,
  };
}

function validate(values) {
  const errors = {};

  if (!values.groupName.trim()) errors.groupName = "errors.sessionUpdate.groupNameRequired";

  const description = values.description.trim();
  if (description.length > 100) {
    errors.description = "errors.sessionUpdate.descriptionTooLong";
  }

  if (!values.location) errors.location = "errors.sessionUpdate.locationRequired";

  const maxPlayers = Number(values.maxPlayers);
  if (!Number.isInteger(maxPlayers)) {
    errors.maxPlayers = "errors.sessionUpdate.maxPlayersRequired";
  } else if (maxPlayers < 2 || maxPlayers > 50) {
    errors.maxPlayers = "errors.sessionUpdate.maxPlayersRange";
  }

  return errors;
}

function UpdateSessionForm({
  initialValues,
  onSubmit,
  onCancel,
  isSubmitting,
  submitError,
  onChangeWhileError,
  formId,
  showActions = true,
}) {
  const { t } = useTranslation();
  const fileInputId = useId();
  const [values, setValues] = useState({
    groupName: initialValues.groupName ?? "",
    description: initialValues.description ?? "",
    location: initialValues.location ?? "",
    maxPlayers: String(initialValues.maxPlayers ?? ""),
    imageId: extractPositiveIntegerFromLink(initialValues.links?.image) ?? "",
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploadError, setUploadError] = useState(null);
  const uploadImageMutation = useUploadImageMutation();

  function handleFileChange(event) {
    const file = event.target.files?.[0] ?? null;
    setSelectedFile(file);
    setUploadError(null);
  }

  async function handleUploadImage() {
    if (!selectedFile) return;

    setUploadError(null);
    try {
      const response = await uploadImageMutation.mutateAsync({ file: selectedFile });
      if (response && response.imageId) {
        setValues((current) => ({ ...current, imageId: String(response.imageId) }));
        setSelectedFile(null);
      }
    } catch (err) {
      setUploadError(err?.key ? err : { key: "errors.imageUpload.network" });
    }
  }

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

  const locationOptions = LOCATIONS.filter((location) => location !== "-");

  return (
    <form id={formId} className="create-session-form" onSubmit={handleSubmit}>
      <div className="create-session-form__grid">
        <label className="field">
          <span className="field__label">{t("sessionUpdate.groupName.label")}</span>
          <input
            type="text"
            name="groupName"
            value={values.groupName}
            onChange={handleChange}
            placeholder={t("sessionUpdate.groupName.placeholder")}
          />
          {fieldErrors.groupName ? <span className="form-error-text">{t(fieldErrors.groupName)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide">
          <span className="field__label">{t("sessionUpdate.description.label")}</span>
          <textarea
            className="session-update-description-input"
            name="description"
            rows="3"
            value={values.description}
            onChange={handleChange}
            placeholder={t("sessionUpdate.description.placeholder")}
          />
          {fieldErrors.description ? <span className="form-error-text">{t(fieldErrors.description)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionUpdate.location.label")}</span>
          <select className="select-input" name="location" value={values.location} onChange={handleChange}>
            <option value="">{t("sessionUpdate.location.placeholder")}</option>
            {locationOptions.map((location) => (
              <option key={location} value={location}>{location}</option>
            ))}
          </select>
          {fieldErrors.location ? <span className="form-error-text">{t(fieldErrors.location)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionUpdate.maxPlayers.label")}</span>
          <input
            type="number"
            name="maxPlayers"
            min="2"
            max="50"
            value={values.maxPlayers}
            onChange={handleChange}
          />
          {fieldErrors.maxPlayers ? <span className="form-error-text">{t(fieldErrors.maxPlayers)}</span> : null}
        </label>

        <div className="field create-session-form__field--wide">
          <span className="field__label">{t("sessionUpdate.coverImage.label")}</span>
          <div className="user-update-avatar-row session-update-cover-row">
            {values.imageId ? (
              <div className="session-update-cover-preview">
                <RawImage
                  imageId={Number(values.imageId)}
                  alt={t("sessionUpdate.coverImage.previewAlt")}
                  style={{ width: "100%", height: "100%", objectFit: "cover" }}
                />
              </div>
            ) : (
              <div className="session-update-cover-empty">
                {t("sessionUpdate.coverImage.noImage")}
              </div>
            )}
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
                  {t("sessionUpdate.coverImage.chooseFile")}
                </label>
                <span className="user-update-avatar-file-name">
                  {selectedFile?.name ?? t("sessionUpdate.coverImage.noFileSelected")}
                </span>
              </div>
              {selectedFile && (
                <button
                  type="button"
                  className="button-secondary"
                  style={{ minHeight: "36px", padding: "0.4rem 0.8rem", fontSize: "0.85rem", width: "fit-content" }}
                  onClick={handleUploadImage}
                  disabled={uploadImageMutation.isPending}
                >
                  {uploadImageMutation.isPending ? t("sessionUpdate.coverImage.uploading") : t("sessionUpdate.coverImage.uploadAction")}
                </button>
              )}
            </div>
          </div>
          {uploadError ? <span className="form-error-text">{uploadError.message ?? t(uploadError.key, uploadError.values)}</span> : null}
        </div>
      </div>

      {submitError ? <div className="status-panel status-panel--error">{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}

      {showActions ? (
        <div className="actions create-session-form__actions">
          <button className="button-primary" type="submit" disabled={isSubmitting}>
            {isSubmitting ? t("sessionUpdate.submit.loading") : t("sessionUpdate.submit.default")}
          </button>
          <button className="button-secondary" type="button" onClick={onCancel} disabled={isSubmitting}>
            {t("sessionUpdate.cancel")}
          </button>
        </div>
      ) : null}
    </form>
  );
}

export default UpdateSessionForm;
