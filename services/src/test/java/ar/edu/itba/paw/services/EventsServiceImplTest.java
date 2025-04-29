package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistenceinterface.EventsDao;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RunWith(MockitoJUnitRunner.class)


public class EventsServiceImplTest {
    @InjectMocks
    private EventsServiceImpl eventsService;

    @Mock
    private EventsDao eventsDaoMock;


    @Test
    public void testGetTeamsWithStats(){
        // 1. SETUP
        long sessionId = 1;
        long eventId = 1;
        Sports sports = Sports.FOOTBALL;

        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        List<UserWithStats<? extends EventStat>> stats = List.of(
                new UserWithStats<>(new User("user1", userId1, null, null, null, null, null, null, 0)
                        , new FootballEventStat(eventId,userId1,5,2,1,"red",90,false), false),

                new UserWithStats<>(new User("user2", userId2, null, null, null, null, null, null, 0)
                        , new FootballEventStat(eventId,userId2,5,2,2,"red",90,false), false)

        );
        Mockito.when(eventsDaoMock.getEventUsersWithStats(eventId,sports)).thenReturn(stats);

        Map<Integer, List<UserWithStats<? extends EventStat>>> map = eventsService.getTeamsWithStats(sessionId, sports);


        Assert.assertNotNull(map);
        Assert.assertEquals(2, map.size());
        Assert.assertTrue(map.containsKey(1));
        Assert.assertTrue(map.containsKey(2));
        Assert.assertEquals(1, map.get(1).size());
        Assert.assertEquals(1, map.get(2).size());
        Assert.assertEquals(userId1, map.get(1).getFirst().getUser().getU_id());
        Assert.assertEquals(userId2, map.get(2).getFirst().getUser().getU_id());
    }
}
