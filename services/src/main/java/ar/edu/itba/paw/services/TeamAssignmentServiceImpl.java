package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SessionService;
import ar.edu.itba.paw.interfaces.TeamAssignmentService;
import ar.edu.itba.paw.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TeamAssignmentServiceImpl implements TeamAssignmentService {

    private final SessionService sessionService;
    private final EventsService eventService;

    @Autowired
    public TeamAssignmentServiceImpl(SessionService sessionService,
                                     EventsService eventService) {
        this.sessionService = sessionService;
        this.eventService   = eventService;
    }

    @Override
    public TeamAssignment buildBase(long eventId, long sessionId) {
        SessionDetails details = sessionService.findSessionDetailsById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));
        Sports sport = details.getSession().getSport();

        Map<Integer, List<User>> teams = eventService.getTeams(eventId);
        List<User> team1      = Optional.ofNullable(teams.get(1)).orElse(Collections.emptyList());
        List<User> team2      = Optional.ofNullable(teams.get(2)).orElse(Collections.emptyList());
        List<User> unassigned = Optional.ofNullable(teams.get(0)).orElse(Collections.emptyList());

        return new TeamAssignment(team1, team2, unassigned);
    }

    @Override
    public TeamAssignment buildFull(long eventId, long sessionId) {
        TeamAssignment base = buildBase(eventId, sessionId);

        List<User> allUsers = new ArrayList<>();
        allUsers.addAll(base.getTeam1());
        allUsers.addAll(base.getTeam2());
        allUsers.addAll(base.getUnassigned());

        List<SessionFootballStats> statsList = eventService.getSessionFootballStatsByEvent(eventId);
        Map<UUID, SessionFootballStats> statsMap = statsList.stream()
                .collect(Collectors.toMap(SessionFootballStats::getU_id, s -> s));

        List<PlayerInfo> players = allUsers.stream()
                .map(u -> new PlayerInfo(u,
                        Optional.ofNullable(statsMap.get(u.getU_id()))
                                .map(SessionFootballStats::getSkillScore)
                                .orElse(0.0)))
                .sorted((a,b) -> Double.compare(b.score, a.score))
                .collect(Collectors.toList());

        return computeBalancedTeams(players);
    }

    @Override
    public List<User> getSessionParticipantsNotInMatch(long sessionId, long eventId) {
        TeamAssignment base = buildBase(eventId, sessionId);
        Set<User> assigned = new HashSet<>();
        assigned.addAll(base.getTeam1());
        assigned.addAll(base.getTeam2());
        assigned.addAll(base.getUnassigned());

        return sessionService.getSesionParticipants(sessionId).stream()
                .filter(u -> !assigned.contains(u))
                .collect(Collectors.toList());

    }

    private static TeamAssignment computeBalancedTeams(List<PlayerInfo> players) {
        List<User> unassigned = new ArrayList<>();
        if (players.size() % 2 != 0) {
            unassigned.add(players.remove(players.size() - 1).user);
        }

        int half = players.size() / 2;
        List<User> team1 = new ArrayList<>(half), team2 = new ArrayList<>(half);
        double score1 = 0, score2 = 0;

        for (PlayerInfo p : players) {
            boolean giveTo1 = team1.size() < half && (team2.size() >= half || score1 <= score2);
            if (giveTo1) {
                team1.add(p.user); score1 += p.score;
            } else {
                team2.add(p.user); score2 += p.score;
            }
        }
        return new TeamAssignment(team1, team2, unassigned);
    }

    private static class PlayerInfo {
        final User user; final double score;
        PlayerInfo(User u, double s) { user = u; score = s; }
    }
}
