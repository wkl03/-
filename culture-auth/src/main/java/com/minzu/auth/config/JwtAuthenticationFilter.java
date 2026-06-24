package com.minzu.auth.config;

import com.minzu.auth.controller.SecurityContext;
import com.minzu.common.exception.BizException;
import com.minzu.common.result.ErrorCode;
import com.minzu.common.utils.JwtUtils;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtils jwtUtils;
    
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = extractToken(request);
            
            if (StringUtils.hasText(token)) {
                try {
                    // 验证 Token
                    if (jwtUtils.validateToken(token)) {
                        Long userId = jwtUtils.getUserId(token);
                        String username = jwtUtils.getUsername(token);
                        String role = jwtUtils.getRole(token);
                        
                        // 设置 Security 上下文
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        username,
                                        null,
                                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                                );
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        
                        // 设置业务上下文
                        SecurityContext.setCurrentUser(userId, username, role);
                    }
                } catch (JwtException e) {
                    log.warn("JWT 验证失败: {}", e.getMessage());
                }
            }
            
            filterChain.doFilter(request, response);
        } finally {
            // 清理上下文
            SecurityContext.clear();
            SecurityContextHolder.clearContext();
        }
    }
    
    /**
     * 从请求头提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // 登录接口不需要认证
        return path.equals("/api/auth/login") || path.equals("/api/auth/register");
    }
}
