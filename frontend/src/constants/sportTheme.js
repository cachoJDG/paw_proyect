// Visual-only theming for sport cards. Maps a sport code to a glyph (used as a
// lightweight placeholder while real cover images are not available yet) and a
// CSS modifier that drives the per-sport accent colors.
import { SPORTS } from "./domain";

const SPORT_THEMES = {
  [SPORTS.football]: { glyph: "⚽", modifier: "market-card--football" },
  [SPORTS.tennis]: { glyph: "🎾", modifier: "market-card--tennis" },
};

const DEFAULT_THEME = { glyph: "🏅", modifier: "market-card--generic" };

export function getSportTheme(sport) {
  return SPORT_THEMES[sport] ?? DEFAULT_THEME;
}
