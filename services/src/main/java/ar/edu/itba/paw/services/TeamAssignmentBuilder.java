package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import ar.edu.itba.paw.persistenceinterface.SessionDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TeamAssignmentBuilder {

    private final SessionDao sessionDao;
    private final EventsDao  eventsDao;

    @Autowired
    public TeamAssignmentBuilder(SessionDao sessionDao,
                                 EventsDao eventsDao) {
        this.sessionDao = sessionDao;
        this.eventsDao  = eventsDao;
    }

    /**
     * Construye la asignación persistida (team1, team2 y unassigned) sin balancear.
     */
    public TeamAssignment buildBase(long eventId, long sessionId) {
        // 1) Obtengo deporte de la sesión
        SessionDetails details = sessionDao
                .findSessionDetailsById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        Sports sport = details.getSession().getSport();

        // 2) Traigo los equipos guardados
        Map<Integer, List<User>> teams = eventsDao.getTeams(eventId, sport);

        List<User> team1     = Optional.ofNullable(teams.get(1)).orElse(Collections.emptyList());
        List<User> team2     = Optional.ofNullable(teams.get(2)).orElse(Collections.emptyList());
        List<User> unassigned = Optional.ofNullable(teams.get(0)).orElse(Collections.emptyList());

        return new TeamAssignment(team1, team2, unassigned);
    }

    /**
     * Construye y balancea los equipos según estadísticas, devolviendo nuevos team1, team2 y unassigned.
     */
    public TeamAssignment buildFull(long eventId, long sessionId) {
        // 1) Base persistida
        TeamAssignment base = buildBase(eventId, sessionId);

        // 2) Reúno todos los usuarios en un listado
        List<User> allUsers = new ArrayList<>(base.getTeam1());
        allUsers.addAll(base.getTeam2());
        allUsers.addAll(base.getUnassigned());

        // 3) Obtengo estadísticas de fútbol para el evento
        List<SessionFootballStats> statsList = eventsDao.getSessionFootballStatsByEvent(eventId);
        Map<UUID, SessionFootballStats> statsMap = statsList.stream()
                .collect(Collectors.toMap(SessionFootballStats::getU_id, s -> s));

        // 4) Empaqueto usuario+puntaje y ordeno descendentemente
        List<PlayerInfo> players = allUsers.stream()
                .map(u -> new PlayerInfo(u,
                        Optional.ofNullable(statsMap.get(u.getU_id()))
                                .map(SessionFootballStats::getSkillScore)
                                .orElse(0.0)))
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .collect(Collectors.toList());

        // 5) Balanceo equipos
        return computeBalancedTeams(players);
    }

    /* Balancea dos equipos de igual tamaño, dejando a unassigned al peor si es impar */
    private static TeamAssignment computeBalancedTeams(List<PlayerInfo> players) {
        List<User> unassigned = new ArrayList<>();
        if (players.size() % 2 != 0) {
            unassigned.add(players.remove(players.size() - 1).user);
        }

        int half = players.size() / 2;
        List<User> team1 = new ArrayList<>(half);
        List<User> team2 = new ArrayList<>(half);
        double score1 = 0, score2 = 0;

        for (PlayerInfo p : players) {
            boolean t1Full = team1.size() >= half;
            boolean t2Full = team2.size() >= half;
            if (!t1Full && (t2Full || score1 <= score2)) {
                team1.add(p.user);
                score1 += p.score;
            } else {
                team2.add(p.user);
                score2 += p.score;
            }
        }
        return new TeamAssignment(team1, team2, unassigned);
    }

    private static class PlayerInfo {
        final User user;
        final double score;
        PlayerInfo(User u, double s) { user = u; score = s; }
    }
}