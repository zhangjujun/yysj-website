package com.yysj.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yysj.common.Result;
import com.yysj.util.SecurityLogUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Spring Security配置
 * 放行/api/v1/cms/auth/login，拦截其他/api/v1/cms/**接口
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF
                .csrf(AbstractHttpConfigurer::disable)
                // 禁用Session
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 配置权限
                .authorizeHttpRequests(auth -> auth
                        // 登录接口放行
                        .requestMatchers("/api/v1/cms/auth/login").permitAll()
                        // 预签名接口需要认证
                        .requestMatchers("/api/v1/upload/**").authenticated()
                        // 公开接口放行
                        .requestMatchers("/api/v1/contact").permitAll()
                        // 前台公开接口放行
                        .requestMatchers("/api/v1/site/**").permitAll()
                        .requestMatchers("/api/v1/partners").permitAll()
                        .requestMatchers("/api/v1/portfolio/**").permitAll()
                        // Actuator放行
                        .requestMatchers("/actuator/**").permitAll()
                        // 其他CMS接口需要认证
                        .requestMatchers("/api/v1/cms/**").authenticated()
                        .anyRequest().permitAll()
                )
                // 添加JWT过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * JWT认证过滤器
     */
    @Slf4j
    @Component
    @RequiredArgsConstructor
    public static class JwtAuthenticationFilter extends OncePerRequestFilter {

        private final JwtConfig jwtConfig;

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {

            String authHeader = request.getHeader("Authorization");
            String requestUri = request.getRequestURI();

            // 仅对CMS接口进行JWT校验
            if (requestUri.startsWith("/api/v1/cms/")) {
                if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
                    SecurityLogUtils.logJwtFail("缺失或格式错误的Authorization头", getClientIp(request));
                    sendUnauthorizedResponse(response, "未登录或登录已过期");
                    return;
                }

                String token = authHeader.substring(7);
                if (!jwtConfig.validateToken(token)) {
                    SecurityLogUtils.logJwtFail("无效或已过期的Token", getClientIp(request));
                    sendUnauthorizedResponse(response, "未登录或登录已过期");
                    return;
                }

                // Token有效，设置Spring Security上下文
                String username = jwtConfig.getUsernameFromToken(token);
                String role = jwtConfig.getRoleFromToken(token);
                org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken authToken =
                        new org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken(
                                username, token, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                filterChain.doFilter(request, response);
            } else {
                // 非CMS接口直接放行
                filterChain.doFilter(request, response);
            }
        }

        private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(response.getWriter(), Result.fail(401, message));
        }

        private String getClientIp(HttpServletRequest request) {
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (StringUtils.hasText(xForwardedFor)) {
                return xForwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
    }
}
