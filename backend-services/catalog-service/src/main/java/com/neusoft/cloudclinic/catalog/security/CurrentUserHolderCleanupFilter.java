package com.neusoft.cloudclinic.catalog.security;

import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class CurrentUserHolderCleanupFilter extends OncePerRequestFilter {

    public CurrentUserHolderCleanupFilter() {
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        CurrentUserHolder.clear();
        SecurityContextHolder.clearContext();
        try {
            filterChain.doFilter(request, response);
        } finally {
            CurrentUserHolder.clear();
            SecurityContextHolder.clearContext();
        }
    }
}
