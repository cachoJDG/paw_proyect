import { describe, expect, it } from "vitest";
import { buildBalancedMatchRecommendation } from "../../data/helpers/matchmaking";

describe("buildBalancedMatchRecommendation", () => {
  it("balances football players using production and discipline stats", () => {
    const recommendation = buildBalancedMatchRecommendation({
      participants: [
        { userId: "a", name: "striker@example.com" },
        { userId: "b", name: "creator@example.com" },
        { userId: "c", name: "steady@example.com" },
        { userId: "d", name: "rough@example.com" },
      ],
      sessionStats: {
        stats: [
          { userMail: "striker@example.com", links: { user: "/api/users/a" }, stats: { goals: 10, assists: 1, minutesPlayed: 900, yellowCards: 1, redCards: 0 } },
          { userMail: "creator@example.com", links: { user: "/api/users/b" }, stats: { goals: 3, assists: 8, minutesPlayed: 900, yellowCards: 0, redCards: 0 } },
          { userMail: "steady@example.com", links: { user: "/api/users/c" }, stats: { goals: 2, assists: 2, minutesPlayed: 900, yellowCards: 0, redCards: 0 } },
          { userMail: "rough@example.com", links: { user: "/api/users/d" }, stats: { goals: 4, assists: 1, minutesPlayed: 900, yellowCards: 8, redCards: 2 } },
        ],
      },
    });

    expect(recommendation).toMatchObject({
      playersWithStats: 4,
    });
    expect(Object.values(recommendation.assignments).sort()).toEqual([1, 1, 2, 2]);
    expect(Math.abs(recommendation.team1.length - recommendation.team2.length)).toBeLessThanOrEqual(1);
    expect(recommendation.ratingGap).toBeLessThan(3);
  });

  it("does not recommend a matchup with fewer than two players", () => {
    expect(buildBalancedMatchRecommendation({
      participants: [{ userId: "a", name: "solo@example.com" }],
      sessionStats: { stats: [] },
    })).toBeNull();
  });
});
