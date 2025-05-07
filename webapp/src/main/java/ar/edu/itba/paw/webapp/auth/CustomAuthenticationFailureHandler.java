package ar.edu.itba.paw.webapp.auth;


import ar.edu.itba.paw.webapp.exception.UserIsGuestException;
import ar.edu.itba.paw.webapp.exception.UserIsNotVerifiedException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest httpServletRequest,
                                        HttpServletResponse httpServletResponse,
                                        AuthenticationException e) throws IOException, ServletException
    {
        if(e instanceof InternalAuthenticationServiceException){
            if(e.getCause() instanceof UserIsNotVerifiedException){
                httpServletResponse.sendRedirect(httpServletRequest.getContextPath() + "/login?error=notverified&email=" + httpServletRequest.getParameter("username"));
            }
            else if(e.getCause() instanceof UserIsGuestException){
                httpServletResponse.sendRedirect(httpServletRequest.getContextPath() + "/login?error=guest");
            }
            else{
                httpServletResponse.sendRedirect(httpServletRequest.getContextPath() + "/login?error=badcredentials");
            }
        }
        else {
            httpServletResponse.sendRedirect(httpServletRequest.getContextPath() + "/login?error=badcredentials");
        }
    }
}