// Reads the shared auth context safely.
import { useContext } from "react";
import { AuthContext } from "../contexts/authContextObject";
import i18n from "../i18n";

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error(i18n.t("errors.useAuth.outsideProvider"));
  }

  return context;
}
