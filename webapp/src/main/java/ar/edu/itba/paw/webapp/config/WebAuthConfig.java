package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.CustomAuthenticationFailureHandler;
import ar.edu.itba.paw.webapp.auth.CustomLoginSuccessHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableWebSecurity
@ComponentScan("ar.edu.itba.paw.webapp.auth")
@PropertySource("classpath:application.properties")
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final CustomLoginSuccessHandler customLoginSuccessHandler;

    @Value("${spring.security.rememberme.key}")
    private String rememberMeKey;

    @Autowired
    public WebAuthConfig(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            CustomLoginSuccessHandler customLoginSuccessHandler) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.customLoginSuccessHandler = customLoginSuccessHandler;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return new CustomAuthenticationFailureHandler();
    }

    @Bean
    public AuthenticationSuccessHandler rememberMeSuccessHandler() {
        return (request, response, authentication) -> {
            response.sendRedirect(request.getContextPath());
        };
    }

    @Override
    public void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }


    @Override
    protected void configure(final HttpSecurity http) throws Exception {
        HttpSecurity disable = http.userDetailsService(userDetailsService)
                .sessionManagement()
                .invalidSessionUrl("/login")
                .and().authorizeRequests()

                /// Login, registro, verificacion de mail y recuperar contraseña
                .antMatchers("/login", "/register", "/register/guest").anonymous()
                .antMatchers("/verify/**").anonymous()
                .antMatchers("/changePassword/**").anonymous()


                /// Profile edit
                .antMatchers("/profile/{id}/details").
                access("@accessHelper.isProfileOwner(#id)")
                .antMatchers("/profile/{id}/password").
                access("@accessHelper.isProfileOwner(#id)")


                /// Dentro de la session
                .antMatchers("/session/{id}/events/create")
                .access("@accessHelper.isSessionCreator(#id)")
                .antMatchers("/session/{id}/events/{eventId}/assignTeams")
                .access("@accessHelper.isSessionCreator(#id)")

                /// Subir estadisticas. creador Y evento valido
                .antMatchers("/session/{id}/events/{eventId}/submitStats")
                .access("@accessHelper.canSubmitStats(#eventId, #id)")
                .antMatchers("/session/{id}/events/{eventId}/submitWinner")
                .access("@accessHelper.canSubmitStats(#eventId,#id)")
                .antMatchers("/session/{id}/events/{eventId}/submitTennisStats")
                .access("@accessHelper.canSubmitStats(#eventId,#id)")
                .antMatchers("/session/{id}/events/{eventId}/submitFootballStats")
                .access("@accessHelper.canSubmitStats(#eventId,#id)")

                .antMatchers("/session/{id}/join-from-email/{userId}")
                .access("@accessHelper.isYourId(#userId)")

                .antMatchers("/session/{id}/exit")
                .access("@accessHelper.isNotCreator(#id)")


                .antMatchers("/session/{id}/request/accept", "/session/{id}/request/reject")
                .access("@accessHelper.isSessionCreator(#id)")

                .antMatchers("/session/{id}/events/**")
                .access("@accessHelper.canAccessSession(#id)")


                .antMatchers("/session/create", "/session/join/**", "/session/*/stats/**").authenticated()
                .antMatchers("/session/", "/session").permitAll()
                .antMatchers("/session/{id:[\\d+]}").permitAll()
                .antMatchers("/").permitAll()
                .antMatchers("/api/ping").permitAll() //TODO quitar esto despues de probar
                .antMatchers("/**").authenticated()
                .and().formLogin()
                .loginPage("/login")
                .failureHandler(authenticationFailureHandler())
                .successHandler(customLoginSuccessHandler)
                .usernameParameter("username")
                .passwordParameter("password")
                .and().rememberMe()
                .rememberMeParameter("rememberme")
                .userDetailsService(userDetailsService)
                .key(rememberMeKey)
                .tokenValiditySeconds((int) TimeUnit.DAYS.toSeconds(30))
                .and().logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login")
                .and().exceptionHandling()
                .accessDeniedPage("/error/403")
                .and().csrf().disable();
    }

    @Override
    public void configure(final WebSecurity web) throws Exception {
        web.ignoring()
                .antMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico", "/error/**");
    }
}