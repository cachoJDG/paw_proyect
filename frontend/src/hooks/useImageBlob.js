// Custom hook to download raw image bytes and display it directly in the UI.
import { useEffect, useState } from "react";
import { fetchImageBlob } from "../data/imagesApi";

export function useImageBlob(imageId) {
  const [imageUrl, setImageUrl] = useState(null);
  const [status, setStatus] = useState("idle"); // idle, loading, success, error

  useEffect(() => {
    if (!imageId) {
      setImageUrl(null);
      setStatus("idle");
      return;
    }

    const abortController = new AbortController();
    let objectUrl = null;

    async function loadImage() {
      setStatus("loading");
      try {
        const { status: respStatus, data: blob } = await fetchImageBlob({
          imageId,
          signal: abortController.signal,
        });

        if (respStatus === 200 && blob) {
          objectUrl = URL.createObjectURL(blob);
          setImageUrl(objectUrl);
          setStatus("success");
        } else {
          setStatus("error");
        }
      } catch (error) {
        if (error.name !== "CanceledError" && error.name !== "AbortError") {
          setStatus("error");
        }
      }
    }

    loadImage();

    return () => {
      abortController.abort();
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [imageId]);

  return { imageUrl, status };
}
