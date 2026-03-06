package com.uracle.emsapbc.controller;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uracle.emsapbc.annotation.CheckFunction;
import com.uracle.emsapbc.base.controller.BaseController;
import com.uracle.emsapbc.base.dto.DataMap;
import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.base.model.Groups.create;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.model.ApiKeyMngt;
import com.uracle.emsapbc.model.ApiTokenMngt;
import com.uracle.emsapbc.model.EmsTemplateDetail;
import com.uracle.emsapbc.model.EmsTemplateList;
import com.uracle.emsapbc.model.ListReceiveYn;
import com.uracle.emsapbc.model.RealSendMail;
import com.uracle.emsapbc.model.SrchSendHistory;
import com.uracle.emsapbc.model.EmsTemplate;
import com.uracle.emsapbc.service.CommonService;
import com.uracle.emsapbc.service.InBoundService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/rest/ems/")
@CheckFunction(prefix = "rest.ems")
@Slf4j
public class TemplateController extends BaseController { 
	
	//EMS 서식 등록
	@PostMapping(Const.URI.INS_EMS_TEMPLATE)
	public ResponseEntity<?> insEmsTemplateList(HttpServletRequest request, @RequestBody @Validated(create.class) final EmsTemplate emsTemplate) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		
		
		JSONObject rstData = new JSONObject();
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);
    		
    		ibService.isValidEmsTemplate(emsTemplate);
    		
    		ibService.registTemplate(emsTemplate);
    		
    		
		} catch (ApiException e1) {
			
			
			String[] rst = new String[2];

			if (!ApiUtils.isNull(aimMsg)) {
				rst = aimMsg.split(Const.API_ERROR_DELIMITER);
			} else {
				rst = e1.getMessage().split(Const.API_ERROR_DELIMITER);
			}
			
			return new ResponseEntity<>(getFailResult(rst[1] , Integer.parseInt(rst[0]) , new JSONObject()), HttpStatus.OK);    	
		} catch (Exception e) {

			log.error(e.getMessage());
			//return new ResponseEntity<>(getFailResult(e.getMessage() ,HttpStatus.INTERNAL_SERVER_ERROR.value() , new JSONObject()), HttpStatus.OK);
			return new ResponseEntity<>(getFailResult("서버에러 발생" ,HttpStatus.INTERNAL_SERVER_ERROR.value() , new JSONObject()), HttpStatus.OK);
		}
		
    	return new ResponseEntity<>(getSuccessResult(rstData),HttpStatus.OK);
    }
	//EMS 서식 조회(리스트)
	@PostMapping(Const.URI.GET_EMS_TEMPLATE_LIST)
	public ResponseEntity<?> getEmsTemplateList(HttpServletRequest request, @RequestBody @Validated(create.class) final EmsTemplateList.Search emsTemplate) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		
		
		JSONObject rstData = new JSONObject();
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);
    		Map<String, Object> result = commonService.getEmsTemplateList(emsTemplate);
        	DataMap<String, Object> dataMap = (DataMap<String, Object>) result.get("data");
        	rstData	= dataMap.build();
    		
		} catch (ApiException e1) {
			
			
			String[] rst = new String[2];

			if (!ApiUtils.isNull(aimMsg)) {
				rst = aimMsg.split(Const.API_ERROR_DELIMITER);
			} else {
				rst = e1.getMessage().split(Const.API_ERROR_DELIMITER);
			}
			
			return new ResponseEntity<>(getFailResult(rst[1] , Integer.parseInt(rst[0]) , new JSONObject()), HttpStatus.OK);    	
		} catch (Exception e) {

			log.error(e.getMessage());
			//return new ResponseEntity<>(getFailResult(e.getMessage() ,HttpStatus.INTERNAL_SERVER_ERROR.value() , new JSONObject()), HttpStatus.OK);
			return new ResponseEntity<>(getFailResult("서버에러 발생" ,HttpStatus.INTERNAL_SERVER_ERROR.value() , new JSONObject()), HttpStatus.OK);
		}
		
    	return new ResponseEntity<>(getSuccessResult(rstData),HttpStatus.OK);
    }
	
	//EMS 서식 조회(상세보기)
	@PostMapping(Const.URI.GET_EMS_TEMPLATE_DETAIL)
	public ResponseEntity<?> getEmsTemplateDetail(HttpServletRequest request, HttpServletResponse response, @RequestBody @Validated(create.class) final EmsTemplateDetail.Search emsTemplate) {
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		
		String resultStr = "";
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);
    		Map<String, Object> result = commonService.getEmsTemplateDetail(emsTemplate);
        	resultStr = (String) (result.get("data"));
    		
		} catch (ApiException e1) {
			
			String[] rst = new String[2];

			if (!ApiUtils.isNull(aimMsg)) {
				rst = aimMsg.split(Const.API_ERROR_DELIMITER);
			} else {
				rst = e1.getMessage().split(Const.API_ERROR_DELIMITER);
			}
			
			return new ResponseEntity<>(getFailResult(rst[1] , Integer.parseInt(rst[0]) , new JSONObject()), HttpStatus.OK);    	
		}
    	catch (Exception e) {
    		
    		log.error(e.getMessage());
			//return new ResponseEntity<>(getFailResult(e.getMessage() ,HttpStatus.INTERNAL_SERVER_ERROR.value() , new JSONObject()), HttpStatus.OK);
			return new ResponseEntity<>(getFailResult("서버에러 발생" ,HttpStatus.INTERNAL_SERVER_ERROR.value() , new JSONObject()), HttpStatus.OK);
		}
    	
    	//Content-Type을 text/html로 보내기 위해 헤더 설정
    	HttpHeaders headers = new HttpHeaders();
    	headers.add("Content-Type", "text/html; charset=UTF-8");
    	return new ResponseEntity<>(resultStr ,headers ,HttpStatus.OK);
	}
}
