package ar.edu.itba.paw.webapp.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class StaticAssetCacheFilter implements Filter {

    private static final int ONE_YEAR_IN_SECONDS = 31536000;
    private static final String CACHE_CONTROL_VALUE = "public, max-age=" + ONE_YEAR_IN_SECONDS + ", immutable";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (response instanceof HttpServletResponse) {
            final HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setHeader("Cache-Control", CACHE_CONTROL_VALUE);
            httpResponse.setDateHeader("Expires", System.currentTimeMillis() + (ONE_YEAR_IN_SECONDS * 1000L));
        }

        chain.doFilter(request, response);
    }
}
