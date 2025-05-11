package ar.edu.itba.paw.services;


import ar.edu.itba.paw.interfaces.EventsService;
import ar.edu.itba.paw.interfaces.SchedulingService;
import ar.edu.itba.paw.models.VerifyRequestModel;
import ar.edu.itba.paw.persistenceinterface.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


/*
Una cron expression se usa para especificar que tan seguido y cuando ejecuto cierta tarea.
tiene 6 campos posibles para <second> <minute> <hour> <day-of-month> <month> <day-of-week>
tambien puede recibir ciertas expresiones para rangos, cada x tiempo, etc


from https://javatechonline.com/spring-scheduling-cron-expression/?utm_source=chatgpt.com#How_To_Write_a_Cron_Expression
6) Forward slash(/) denotes a period of time

For example, the expression “0 0/30 2-4 * * *” denotes ‘2:00, 2:30, 3:00, 3:30, 4:00 and 4:30AM every day’.
 */
@Service
public class SchedulingServiceImpl implements SchedulingService {


    private final Logger LOGGER = LoggerFactory.getLogger(SchedulingServiceImpl.class);
    private final EventsService eventsService;
    private final UserDao userDao;

    @Autowired
    public SchedulingServiceImpl(final EventsService eventsService, UserDao userDao) {
        this.eventsService = eventsService;
        this.userDao = userDao;
    }

    @Override
    @Transactional
    @Scheduled(cron = "1 0/10 * * * *")
    public void finishEvents() {
        eventsService.finishScheduledEvents();
        LOGGER.info("Scheduled task finished events executed");
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void deleteOldMailRequests() {
        List<VerifyRequestModel> requests = userDao.getAllMailRequests();
        for (VerifyRequestModel r : requests){
            if(r.isExpired()){
                userDao.deleteVerificationRequest(r.getRequestId());
            }
        }
        LOGGER.info("Scheduled task delete old email verification requests executed");
    }
}
