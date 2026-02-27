package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

public class getUserFilterForm {

    @QueryParam("page")
    @DefaultValue("1")
    @Min(1)
    private Integer page;

    @QueryParam("pageSize")
    @DefaultValue("18")
    @Min(1) @Max(30)
    private Integer pageSize;

    public getUserFilterForm() {

    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
