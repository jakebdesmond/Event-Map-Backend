package com.desmond.mapeventsapp.configuration;

import com.desmond.mapeventsapp.filter.JwtTokenAuthenticationProcessingFilter;
import com.desmond.mapeventsapp.filter.LoginProcessingFilter;
import com.desmond.mapeventsapp.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter
{
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception
    {
        auth.userDetailsService(userDetailsService).passwordEncoder(bCryptPasswordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception
    {
        final String loginEndpoint = "/login";
        final String registrationEndpoint = "/users/registration";
        final String eventCategoriesEndpoint = "/events/categories";
        final String eventAuthorizationsEndpoint = "/events/authorizations";
        final String eventsEndpoint = "/events";
        final String eventsEndpoint2 = "/events/**";
        final String eventsFilterEndpoint = "/events/filter";
        final String groupsEndpoint = "/groups";
        final String groupsEndpoint2 = "/groups/**";
        final String filesEndpoint = "/files/**";
        final String messageBoardsEndpoint = "/messageBoards/**";
        final String testEndpointUnauthenticated = "/test/unauthenticated";

        http.csrf().disable().cors()
                .and()
                .authorizeRequests()
                    .antMatchers(loginEndpoint, registrationEndpoint, "/h2-console/**", eventCategoriesEndpoint, eventAuthorizationsEndpoint).permitAll()
                    .antMatchers(HttpMethod.GET, eventsEndpoint, groupsEndpoint, groupsEndpoint2, "/users/**", filesEndpoint, eventsEndpoint2, messageBoardsEndpoint, testEndpointUnauthenticated).permitAll()
                    .antMatchers(HttpMethod.POST, eventsFilterEndpoint).permitAll()
                .anyRequest().authenticated()
                .and()
                .addFilterBefore(new LoginProcessingFilter(authenticationManager(), loginEndpoint), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new JwtTokenAuthenticationProcessingFilter(), UsernamePasswordAuthenticationFilter.class)
                //return 401 instead of 403 with missing or malformed JWT:
                .exceptionHandling().authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));

        // add this line to use H2 web console
        http.headers().frameOptions().disable();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource()
    {
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList("*"));
        config.setAllowedMethods(Arrays.asList("*"));
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowCredentials(true);
        config.applyPermitDefaultValues();

        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
