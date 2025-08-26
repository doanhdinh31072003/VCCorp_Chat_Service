package com.example.bai7.configSecurity;

import com.example.bai7.enumEntity.ErrorEntity;
import com.example.bai7.exception.AppException;
import com.example.bai7.repository.InvalidatedTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
@Component
public class CustomJwtDecoder implements JwtDecoder {
    @Value("${jwt.sign-key}")
    String sign_key;
    @Autowired
    InvalidatedTokenRepository invalidatedTokenRepository;
    @Override
    public Jwt decode(String token)  {
        //tao doi tuong ky su dung de ki token su dkhoa bi mayt va thuat toan hmac
        SecretKeySpec secretKeySpec=new SecretKeySpec(sign_key.getBytes(),"HS512");
        NimbusJwtDecoder nimbusJwtDecoder= NimbusJwtDecoder.withSecretKey(secretKeySpec)
                        .macAlgorithm(MacAlgorithm.HS512).
                build();
        Jwt jwt=nimbusJwtDecoder.decode(token);
        if(invalidatedTokenRepository.findById(jwt.getId()).isPresent()){
            throw new AppException(ErrorEntity.TOKEN_INVALID);
        }
        return jwt;
    }
}
