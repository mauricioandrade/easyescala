package br.com.easyescala.identity.web;

import br.com.easyescala.identity.service.RequestIdentityResolver;
import br.com.easyescala.shared.error.ProblemResponseWriter;
import br.com.easyescala.shared.tenant.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
class SecurityConfig {

    private static final String COMPANY_ADMIN = Role.COMPANY_ADMIN.name();
    private static final String MANAGER = Role.MANAGER.name();
    private static final String[] TENANT_ROLES = {Role.COMPANY_ADMIN.name(), Role.MANAGER.name(), Role.EMPLOYEE.name()};

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, RequestIdentityResolver identityResolver,
            ProblemResponseWriter problemWriter) throws Exception {
        http
                .csrf(csrf -> csrf.spa())
                .securityContext(context -> context
                        .securityContextRepository(new RequestAttributeSecurityContextRepository()))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .addFilterBefore(new ActiveMembershipFilter(identityResolver, problemWriter), AuthorizationFilter.class)
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> problemWriter.write(response,
                                HttpStatus.UNAUTHORIZED, "unauthenticated", "Entre para continuar."))
                        .accessDeniedHandler(new HidingAccessDeniedHandler(problemWriter)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error", "/actuator/health", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/v1/public/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/logout").permitAll()
                        .requestMatchers("/api/v1/auth/**").authenticated()
                        .requestMatchers("/api/v1/platform/**").hasRole(Role.PLATFORM_ADMIN.name())
                        .requestMatchers(HttpMethod.GET, "/api/v1/subscription").hasAnyRole(COMPANY_ADMIN, MANAGER)
                        .requestMatchers("/api/v1/members/**", "/api/v1/invitations/**", "/api/v1/subscription/**")
                        .hasRole(COMPANY_ADMIN)
                        .requestMatchers("/api/v1/employees/**").hasAnyRole(COMPANY_ADMIN, MANAGER)
                        .requestMatchers("/api/v1/me/**").hasAnyRole(TENANT_ROLES)
                        .requestMatchers(HttpMethod.GET, "/api/v1/departments").hasAnyRole(COMPANY_ADMIN, MANAGER)
                        .requestMatchers(HttpMethod.GET, "/api/v1/holidays").hasAnyRole(COMPANY_ADMIN, MANAGER)
                        .requestMatchers("/api/v1/holidays/**").hasRole(COMPANY_ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/v1/shifts", "/api/v1/schedule-patterns/**",
                                "/api/v1/schedule-settings", "/api/v1/coverage-requirements")
                        .hasAnyRole(COMPANY_ADMIN, MANAGER)
                        .requestMatchers("/api/v1/shifts/**", "/api/v1/schedule-patterns/**",
                                "/api/v1/schedule-settings/**", "/api/v1/coverage-requirements/**")
                        .hasRole(COMPANY_ADMIN)
                        .requestMatchers("/api/v1/schedules/**", "/api/v1/known-warnings/**")
                        .hasAnyRole(COMPANY_ADMIN, MANAGER)
                        .requestMatchers("/api/v1/establishments/**", "/api/v1/departments/**")
                        .hasRole(COMPANY_ADMIN)
                        .requestMatchers("/api/v1/notifications/**").hasAnyRole(TENANT_ROLES)
                        .anyRequest().denyAll());
        return http.build();
    }
}
