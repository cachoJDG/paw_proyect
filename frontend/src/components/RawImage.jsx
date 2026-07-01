// Reusable component to render images fetched as raw blobs.
import { useImageBlob } from "../hooks/useImageBlob";

/**
 * Renders an image using raw bytes downloaded from the server,
 * with clean memory revocation and customizable fallback content.
 *
 * @param {Object} props
 * @param {number|string|null|undefined} props.imageId - Unique image ID.
 * @param {string} [props.alt] - Alt text.
 * @param {string} [props.className] - CSS class names.
 * @param {React.ReactNode} [props.fallback] - Content to render during loading or error.
 */
function RawImage({ imageId, alt = "", className = "", fallback = null, ...props }) {
  const { imageUrl, status } = useImageBlob(imageId);

  if (status === "success" && imageUrl) {
    return <img src={imageUrl} alt={alt} className={className} {...props} />;
  }

  return fallback;
}

export default RawImage;
