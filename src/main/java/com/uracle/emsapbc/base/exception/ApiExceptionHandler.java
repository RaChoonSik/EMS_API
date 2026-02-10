package com.uracle.emsapbc.base.exception;

import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.uracle.emsapbc.base.controller.BaseController;
import com.uracle.emsapbc.common.Const;

import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class ApiExceptionHandler {

	/** 정상 출력 : E(Http : 200) 에러코드 출력 : O (Http : 500) */
    @Value("${api.ErrorType}")
    protected String apiErrorType;

	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<?> NoHandlerFoundException(HttpServletRequest request, Exception e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(BaseController.getException("Not Found",null));
	}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest webRequest) throws JsonProcessingException{
    	 BindingResult bindingResult = ex.getBindingResult();
         StringBuilder builder = new StringBuilder();
         for (FieldError fieldError : bindingResult.getFieldErrors()) {
             builder.append("[");
             builder.append(fieldError.getField());
             builder.append("](은)는 ");
             builder.append("필수 입력값 입니다.");
             builder.append(" 입력된 값: [");
             builder.append(fieldError.getRejectedValue());
             builder.append("]");
             builder.append(System.lineSeparator());
         }

         JSONObject data = null;
     	if (apiErrorType.equalsIgnoreCase(Const.ApiErrorType.TWOHUNDRED)) {
    		
    		return ResponseEntity.ok().body(BaseController.getException(builder.toString(), data));
    	} else {
    		
    		return ResponseEntity.badRequest().body(BaseController.getException(builder.toString(), data));
    	}	
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleValidationExceptions(HttpMessageNotReadableException ex){
    	JSONObject data = new JSONObject();
    	
     	if (apiErrorType.equalsIgnoreCase(Const.ApiErrorType.TWOHUNDRED)) {
    		
    		return ResponseEntity.ok().body(BaseController.getException("[Malformed JSON request] JSON 요청 값 형식 오류입니다."+ex.getMessage(), data));
     	} else {
    		
    		return ResponseEntity.badRequest().body(BaseController.getException("[Malformed JSON request] JSON 요청 값 형식 오류입니다."+ex.getMessage(), data));
    	}	
    }
}
