package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.filters.JwtTokenFilter;
import ar.edu.itba.paw.webapp.auth.filters.BasicAuthFilter;
import ar.edu.itba.paw.webapp.auth.handlers.AccessDeniedHandler;
import ar.edu.itba.paw.webapp.auth.handlers.AuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
@ComponentScan("ar.edu.itba.paw.webapp.auth")
@PropertySource("classpath:application.properties")
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenFilter jwtTokenFilter;

    @Autowired
    private BasicAuthFilter basicAuthFilter;

    @Autowired
    private AuthenticationEntryPoint restAuthenticationEntryPoint;

    @Autowired
    private AccessDeniedHandler restAccessDeniedHandler;

    @Autowired
    public WebAuthConfig(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder)
    {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }

    @Override
    protected void configure(final HttpSecurity http) throws Exception {
        HttpSecurity disable =
                http
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .exceptionHandling()
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler)
                .and()
                .authorizeRequests()

                .antMatchers(HttpMethod.GET, "/api/sessions").permitAll()
                .antMatchers(HttpMethod.GET, "/api/sessions/{id}").permitAll()
                .antMatchers(HttpMethod.POST, "/api/sessions").authenticated()
                .antMatchers(HttpMethod.PATCH, "/api/sessions/{id}").authenticated()
                .antMatchers(HttpMethod.DELETE, "/api/sessions/{id}").authenticated()
                .antMatchers(HttpMethod.POST, "/api/sessions/{id}/participants").authenticated()
                .antMatchers(HttpMethod.POST, "/api/sessions/participants").authenticated()
                .antMatchers(HttpMethod.POST, "/api/users").permitAll()
                .antMatchers(HttpMethod.PATCH, "/api/users/{id}").permitAll() //forgot password
                .antMatchers(HttpMethod.PUT, "/api/users/{id}/password").permitAll()
                .antMatchers(HttpMethod.GET, "/api/users/verification-requests/*").permitAll()
                .antMatchers(HttpMethod.POST, "/api/users/verification-requests").permitAll()
                .antMatchers(HttpMethod.DELETE, "/api/sessions/{id}/participants/{userId}").authenticated()
                .antMatchers(HttpMethod.GET, "/api/sessions/{id}/participants/{userId}").authenticated()
                .antMatchers(HttpMethod.PATCH, "/api/sessions/{id}/participants/{userId}").authenticated()
                .antMatchers(HttpMethod.GET, "/api/sessions/{id}/participants").permitAll()
                .antMatchers(HttpMethod.GET, "/api/sessions/{id}/stats").permitAll()
                .antMatchers(HttpMethod.GET, "/api/events").permitAll()
                .antMatchers(HttpMethod.GET, "/api/events/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/users/friend-requests").authenticated()
                .antMatchers(HttpMethod.POST, "/api/users/friend-requests").authenticated()
                .antMatchers(HttpMethod.PATCH, "/api/users/friend-requests/{requestId}").authenticated()
                .antMatchers(HttpMethod.DELETE, "/api/users/friend-requests/{requestId}").authenticated()
                .antMatchers(HttpMethod.GET, "/api/users").permitAll()
                .antMatchers(HttpMethod.GET, "/api/users/*").permitAll()
                .antMatchers(HttpMethod.POST, "/api/images/{imageId}").authenticated()
                .antMatchers(HttpMethod.GET, "/api/images/{imageId}").permitAll()
                .antMatchers("/api/ping").permitAll()
                .antMatchers("/api/**").authenticated()
                .antMatchers(HttpMethod.GET, "/**").permitAll()
                .antMatchers("/**").authenticated()
                .and().headers().cacheControl().disable()
                .and()
                .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(basicAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .cors().and().csrf().disable();

    }

    @Override
    public void configure(final WebSecurity web) throws Exception {
        web.ignoring()
                .antMatchers("/index.html", "/css/**", "/js/**", "/images/**", "/assets/**", "/error/**");
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        //Permisos Básicos
        config.setAllowCredentials(true);
        config.setAllowedOriginPatterns(Collections.singletonList("*"));

        // 2. Headers permitidos para ENVIAR (Request)
        config.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Cache-Control",
                "Content-Type",
                "If-Match",
                "If-None-Match",
                "If-Modified-Since"
        ));

        //Métodos
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"));

        // Headers expuestos para LEER (Response)
        config.setExposedHeaders(Arrays.asList(
                "X-SportTrack-Access-Token",
                "X-SportTrack-Refresh-Token",
                "X-Total-Count",
                "WWW-Authenticate",
                "Location",
                "ETag",
                "Last-Modified",
                "Link"
        ));

        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
