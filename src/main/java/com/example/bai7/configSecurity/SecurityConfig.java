package com.example.bai7.configSecurity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
//cho phep su dung security
public class SecurityConfig {
    @Autowired
    ExceptionHandleFilter exceptionHandleFilter;
    @Autowired
    CustomJwtDecoder customJwtDecoder;
    @Autowired
    JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        String[] PUBLIC_ENDPOINT={"user/login","user/logout","user/register"};
        httpSecurity.authorizeHttpRequests(request->
                request.requestMatchers(HttpMethod.POST,PUBLIC_ENDPOINT).permitAll()
                        .requestMatchers("/ws/**", "/ws-native/**","/download/**").permitAll()
                        .anyRequest().authenticated());

        httpSecurity.csrf(AbstractHttpConfigurer::disable);
       httpSecurity.oauth2ResourceServer(configuer->configuer.jwt(jwtConfigurer -> jwtConfigurer.decoder(customJwtDecoder))
               .authenticationEntryPoint(jwtAuthenticationEntryPoint))
               .addFilterBefore(exceptionHandleFilter,UsernamePasswordAuthenticationFilter.class);
return  httpSecurity.build();
    }
}
