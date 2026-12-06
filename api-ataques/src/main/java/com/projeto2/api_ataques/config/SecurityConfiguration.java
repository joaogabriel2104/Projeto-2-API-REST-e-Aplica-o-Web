package com.projeto2.api_ataques.config;

import java.io.IOException;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, MessageSource messageSource) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .httpBasic(Customizer.withDefaults())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) ->
                                escreverErroSeguranca(
                                        response,
                                        401,
                                        messageSource.getMessage("error.label.unauthorized", null, request.getLocale()),
                                        messageSource.getMessage("error.message.unauthenticated", null, request.getLocale())))
                        .accessDeniedHandler((request, response, exception) ->
                                escreverErroSeguranca(
                                        response,
                                        403,
                                        messageSource.getMessage("error.label.forbidden", null, request.getLocale()),
                                        messageSource.getMessage("error.message.forbidden", null, request.getLocale()))))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/admin.js", "/favicon.ico").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ataques/admin/acesso").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/ataques", "/api/ataques/**")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/ataques").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/ataques/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/ataques/**").hasRole("ADMIN")
                        .anyRequest().denyAll());

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder passwordEncoder, Environment environment) {
        String readerUsername = environment.getRequiredProperty("app.security.reader.username");
        String readerPassword = environment.getRequiredProperty("app.security.reader.password");
        String adminUsername = environment.getRequiredProperty("app.security.admin.username");
        String adminPassword = environment.getRequiredProperty("app.security.admin.password");

        UserDetails reader = User.withUsername(readerUsername)
                .password(passwordEncoder.encode(readerPassword)).roles("USER").build();
        UserDetails admin = User.withUsername(adminUsername)
                .password(passwordEncoder.encode(adminPassword)).roles("ADMIN").build();
        return new InMemoryUserDetailsManager(reader, admin);
    }

    private void escreverErroSeguranca(
            jakarta.servlet.http.HttpServletResponse response,
            int status,
            String erro,
            String mensagem) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"status":%d,"error":"%s","message":"%s"}
                """.formatted(status, erro, mensagem));
    }
}