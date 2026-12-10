package com.devdelima.cinemaapi.shared.response;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ApiResponseFactory {
    public <T>ResponseEntity<ApiResponse<T>> success(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            T data){
        var response = ApiResponse.success(
                status.value(),
                message,
                request.getRequestURI(),
                data);

        return ResponseEntity.status(status).body(response);
    }
}
