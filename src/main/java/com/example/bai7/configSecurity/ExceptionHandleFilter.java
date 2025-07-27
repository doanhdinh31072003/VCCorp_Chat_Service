package com.example.bai7.configSecurity;


import com.example.bai7.exception.AppException;
import com.example.bai7.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ExceptionHandleFilter extends GenericFilter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        try {
            filterChain.doFilter(servletRequest, servletResponse);
        } catch (AppException appException) {
            handleException((HttpServletResponse) servletResponse, appException.getErrorEntity().getCode(), appException.getErrorEntity().getMessage());
        } catch (Exception ex) {
            handleException((HttpServletResponse) servletResponse, 403, ex.getMessage());
        }
    }
    private void handleException(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiResponse<?> apiResponse = ApiResponse.builder()
                .code(code)
                .message(message)
                .build();
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonResponse = objectMapper.writeValueAsString(apiResponse);
        response.getWriter().write(jsonResponse);
        response.flushBuffer();
    }
    @Override
    public void destroy() {
        super.destroy();
    }
}
