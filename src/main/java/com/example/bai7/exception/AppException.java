package com.example.bai7.exception;
import com.example.bai7.enumEntity.ErrorEntity;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppException extends  RuntimeException {
    ErrorEntity errorEntity;
}
