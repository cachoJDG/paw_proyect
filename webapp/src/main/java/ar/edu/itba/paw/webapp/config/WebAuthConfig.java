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

    // POR LO QUE ENTIENDO DE ESTE SETUP:

    // los antMatchers son reglas que cuando vos intentas pegarle a un endpoint, se
    // fija si matchea con alguna
    // POR DEFAULT Y ACA NO ESTA ESCRITO spring te va a patear a la pagina
    // configurada como LoginPage
    // el invalidSessionUrl es cuando estas "logueado" pero la sesion es invalida
    // por algun motivo (ej: expirada)
    // Y el AccessDeniedPage te lo tira cuando vos estas logueado con una sesion
    // valida, pero no tenes
    // permiso para acceder a ese recurso (ejemplo un rol USER intenta entrar a
    // /admin que le pide rol ADMIN)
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


                /// Que sea tu ID para unirte a la sesion desde el mail
                .antMatchers("/session/{id}/join-from-email/{userId}")
                .access("@accessHelper.isYourId(#userId)")

                .antMatchers("/session/{id}/exit")
                .access("@accessHelper.isNotCreator(#id)")


                .antMatchers("/session/{id}/request/accept", "/session/{id}/request/reject")
                .access("@accessHelper.isSessionCreator(#id)")

                .antMatchers("/session/{id}/events/**")
                .access("@accessHelper.canAccessSession(#id)")


                .antMatchers("/session/create", "/session/join/**", "/session/*/stats/**").authenticated()
                .antMatchers("/session/", "/session").permitAll()// por ahora esto esta para que los invitados puedan
                                                                 // ver las
                .antMatchers("/session/{id:[\\d+]}").permitAll() // y temporalmente unirse a ellas, este tendriamos que
                                                                 // chequear para las privadas como hacemos
                .antMatchers("/").permitAll()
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