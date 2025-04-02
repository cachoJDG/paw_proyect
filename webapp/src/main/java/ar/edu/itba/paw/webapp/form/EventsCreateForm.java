package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Size;

public class EventsCreateForm {
    @Size(min = 1, max = 50)
    private String location;
}
