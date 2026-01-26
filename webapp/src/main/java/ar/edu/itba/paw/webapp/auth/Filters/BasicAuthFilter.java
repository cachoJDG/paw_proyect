package ar.edu.itba.paw.webapp.auth.filters;

// You need to import your Service interfaces
// import ar.edu.itba.paw.service.UserService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
        import org.springframework.security.core.userdetails.UserDetailsService;
        import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class BasicAuthFilter extends OncePerRequestFilter {

    private static final String BASIC_PREFIX = "Basic ";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;
    private final UserService userService; // Needed to fetch the User model for JWT generation

    @Autowired
    public BasicAuthFilter(final AuthenticationManager authenticationManager,
                           final JwtTokenUtil jwtTokenUtil,
                           final UserDetailsService userDetailsService,
                           final UserService userService) {

        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        // 1. Ignore if not Basic Auth
        if (!StringUtils.hasText(header) || !header.startsWith(BASIC_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            String base64Credentials = header.substring(BASIC_PREFIX.length()).trim();
            byte[] credDecoded = Base64Utils.decodeFromString(base64Credentials);
            String credentials = new String(credDecoded, StandardCharsets.UTF_8);

            final String[] values = credentials.split(":", 2);
            String email = values[0];
            String password = values[1];

            Authentication authResult = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            SecurityContextHolder.getContext().setAuthentication(authResult);

            // 5. Generate Initial JWTs
            Optional<User> userMaybe = Optional.ofNullable(userService.findUserByEmail(email));
             if (userMaybe.isPresent()) {
                 User user = userMaybe.get();
                 response.setHeader("X-SportTrack-Access-Token", jwtTokenUtil.generateAccessToken(user));
                 response.setHeader("X-SportTrack-Refresh-Token", jwtTokenUtil.generateRefreshToken(user));
             }

        } catch (AuthenticationException e) {
            SecurityContextHolder.clearContext();
            response.addHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"PawApp\"");
        }

        chain.doFilter(request, response);
    }
}