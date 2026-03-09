package com.uracle.emsapbc.base.controller;

import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import com.uracle.emsapbc.base.dto.ResultDto;
import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.base.service.BaseService;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.service.CommonService;
import com.uracle.emsapbc.service.InBoundService;

import lombok.extern.slf4j.Slf4j;




@Controller
@Slf4j
public class BaseController {
	/** 정상 출력 : E(Http : 200) 에러코드 출력 : O (Http : 500) */
    @Value("${api.ErrorType}")
    protected String apiErrorType;
	
    /**
	 *	# API 사용 모드
	 *	# A : API , B : Batch
	 */
	@Value("${api.exeMode}")
	protected String apiExeMode;
	
	@Value("${token.use.yn}")			
	protected String tokenUseYn;
	
	
	@Autowired
	protected BaseService baseService;

	@Autowired
	protected CommonService commonService;
	
	@Autowired
	protected InBoundService ibService;
	
	
	
	
	public static Object getSuccessResult(JSONObject data) {
		return new ResultDto<>().setResultcode(Const.ResultCode.SUCCESS)
				.setResultmessage("success")
				.setData(data);
	}

	public static Object getFailResult(String errMsg, int code , JSONObject data) {
		 return new ResultDto<>().setResultcode(String.valueOf(code))
				 .setResultmessage(errMsg)
				 .setData(data);
	 }

	 public static Object getApiExceptionResult(String msg, JSONObject data) {
		 
		 return new ResultDto<>().setResultcode(Const.ResultCode.FAIL)
				 .setResultmessage(msg)
				 .setData(data);
	 }
	 
	 public static Object getExceptionResult(String msg, JSONObject data) {
		 return new ResultDto<>().setResultcode(Const.ResultCode.FAIL)
				 .setResultmessage(msg + " 처리 중 에러가 발생하였습니다.")
				 .setData(data);
	 }
	 
	 public static Object getNoUseResult() {
		 return new ResultDto<>().setResultcode(Const.ResultCode.FAIL)
				 .setResultmessage("해당 API는 사용 중지 중입니다.")
				 .setData(new JSONObject());
	 }
	 public static Object getNoDefResult() {
		 return new ResultDto<>().setResultcode(Const.ResultCode.FAIL)
				 .setResultmessage("해당 API는 정의 되어 있지 않습니다.")
				 .setData(new JSONObject());
	 }	 
 
	 public static Object getException(String errMsg, JSONObject data) {
		 return new ResultDto<>().setResultcode(Const.ResultCode.MENDATORY_FAIL)
				 .setResultmessage(errMsg)
				 .setData(data);
	 }
	 protected ResponseEntity retApiException(String msg, JSONObject data) {
		 
     	if (apiErrorType.equalsIgnoreCase(Const.ApiErrorType.TWOHUNDRED)) {
    		
    		return new ResponseEntity<>(getApiExceptionResult(msg, data),HttpStatus.OK);	
    	} else {

    		return new ResponseEntity<>(getApiExceptionResult(msg, data),HttpStatus.INTERNAL_SERVER_ERROR);
    	}
	 }
	 
	 protected ResponseEntity retCommonException(String funcNm, JSONObject data) {
		 
     	if (apiErrorType.equalsIgnoreCase(Const.ApiErrorType.TWOHUNDRED)) {
    		
    		return new ResponseEntity<>(getExceptionResult(funcNm, data),HttpStatus.OK);	
    	} else {

    		return new ResponseEntity<>(getExceptionResult(funcNm, data),HttpStatus.INTERNAL_SERVER_ERROR);
    	}
	 }
	 
	 public static void inspectApiMsg(HttpServletRequest request) throws Exception {
		 
		 String aim = (String) request.getAttribute(Const.AIM);
		 if (!ApiUtils.isNull(aim)) {
			 request.setAttribute(Const.AIM, Const.BLANK);
			 throw new ApiException(aim);
		 }
	 }
}
