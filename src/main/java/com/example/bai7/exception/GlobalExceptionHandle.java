package com.example.bai7.exception;
import com.example.bai7.enumEntity.ErrorEntity;
import com.example.bai7.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandle {
@ExceptionHandler(AppException.class)
    public ResponseEntity<?> handleAppException(AppException appException){
    ErrorEntity errorEntity=appException.getErrorEntity();
    //tao doi tuong APi tra ve du lieu cho client
    ApiResponse<?> apiResponse=ApiResponse.builder().
    code(errorEntity.getCode())
            .message(errorEntity.getMessage()).
            build();
   return  ResponseEntity.status(errorEntity.getCode()).body(apiResponse);
}
}
