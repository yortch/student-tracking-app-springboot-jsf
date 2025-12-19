package org.xtremebiker.jsfspring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.xtremebiker.jsfspring.Service.UserDetailsServiceImpl;
import org.xtremebiker.jsfspring.view.CustomAuthenticationSuccessHandler;

import java.util.Arrays;


@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors().and()
                .authorizeRequests()
                // Allow access to REST API endpoints for Angular
                .antMatchers("/api/v1/auth/**").permitAll()
                .antMatchers("/api/v1/advertisements").permitAll()
                .antMatchers("/api/v1/contact").permitAll()
                // Allow access to H2 console
                .antMatchers("/h2-console/**").permitAll()
                // Allow access to login, home, view-advertisement, and about pages without authentication
                .antMatchers("/ui/login.xhtml", "/ui/contact.xhtml", "/ui/about.xhtml", "/ui/home.xhtml", "/ui/view-advertisement.xhtml", "/javax.faces.resource/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/ui/login.xhtml")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/ui/index.xhtml")
                .failureUrl("/ui/login.xhtml?error=true")
                .and()
                .logout()
                .logoutSuccessUrl("/ui/home.xhtml")
                .and()
                .csrf().disable()
                .headers().frameOptions().sameOrigin(); // Allow H2 console frames
    }

//
//    @Override
//    protected void configure(HttpSecurity http) throws Exception {
//        http
//                .authorizeRequests()
//                .antMatchers("/ui/login.xhtml", "/ui/home.xhtml", "/javax.faces.resource/**").permitAll()
//                .anyRequest().authenticated()
//                .and()
//                .formLogin()
//                .loginPage("/ui/login.xhtml")
//                .loginProcessingUrl("/login")
//                .defaultSuccessUrl("/ui/index.xhtml")
//                .failureUrl("/ui/login.xhtml?error=true")
//                .and()
//                .logout()
//                .logoutSuccessUrl("/ui/home.xhtml")
//                .and()
//                .csrf().disable();
//    }


    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * CORS configuration for REST API access from Angular frontend
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}