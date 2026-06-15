// Visual-only theming for sport cards. Maps a sport code to a glyph (used as a
// lightweight placeholder while real cover images are not available yet) and a
// CSS modifier that drives the per-sport accent colors.
import { SPORTS } from "./domain";

const SPORT_THEMES = {
  [SPORTS.football]: { glyph: "⚽", modifier: "sport-theme--football" },
  [SPORTS.tennis]: { glyph: "🎾", modifier: "sport-theme--tennis" },
};

const DEFAULT_THEME = { glyph: "🏅", modifier: "sport-theme--generic" };

export function getSportTheme(sport) {
  return SPORT_THEMES[sport] ?? DEFAULT_THEME;
}
