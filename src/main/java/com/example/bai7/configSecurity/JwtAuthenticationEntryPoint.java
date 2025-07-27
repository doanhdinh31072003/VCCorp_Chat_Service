package com.example.bai7.configSecurity;
import com.example.bai7.enumEntity.ErrorEntity;
import com.example.bai7.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
// response dai dien cho phan hoi khi co loi xac thuc den cho nguoi dung
        response.setStatus(401);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiResponse<?> apiResponse=ApiResponse.builder().
        code(401)
                .result(ErrorEntity.TOKEN_INVALID.getMessage()).
                build();
        ObjectMapper objectMapper=new ObjectMapper();
        String jsonBody=objectMapper.writeValueAsString(apiResponse);
        response.getWriter().write(jsonBody);
        response.flushBuffer();
    }
}
