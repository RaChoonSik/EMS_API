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
import com.uracle.emsapbc.service.CommonService;
import com.uracle.emsapbc.service.InBoundService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/rest/ems/")
@CheckFunction(prefix = "rest.ems")
@Slf4j
public class Controller extends BaseController {

	/**
	 *	# API 사용 모드
	 *	# A : API , B : Batch

	 */
	@Value("${api.exeMode}")			
    private String apiExeMode;
	
	@Value("${token.use.yn}")			
    private String tokenUseYn;
	
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private InBoundService ibService;
	
	/**
	 * 토큰발행
	 */
	@PostMapping(Const.URI.GET_AUTH_TOKEN)
	public ResponseEntity<?> getAuthToken(HttpServletRequest request, @RequestBody @Validated(create.class) final ApiKeyMngt keyMngt) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		if (tokenUseYn.equalsIgnoreCase(Const.YN.NO)) {
			return new ResponseEntity<>(getFailResult("토큰 사용 중지 모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);
		}
		
		
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		
		JSONObject rstData = new JSONObject();
    	try {

    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		Map<String, Object> result = commonService.getAuthToken(keyMngt);
        	DataMap<String, Object> dataMap = (DataMap<String, Object>) result.get("data");
        	//JSONObject jsonData	= dataMap.put("campaignNo",((CampaignDto) result.get("getCampaign")).getCampaignNo()).build();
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
	

	
	@PostMapping(Const.URI.DELETE_AUTH_TOKEN)
	public ResponseEntity<?> deleteAuthToken(HttpServletRequest request, @RequestBody @Validated(create.class) final ApiTokenMngt tokenMngt) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		if (tokenUseYn.equalsIgnoreCase(Const.YN.NO)) {
			return new ResponseEntity<>(getFailResult("토큰 사용 중지 모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);
		}
		
		
		// Token체크용 Ctrl c Ctrl v
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		// Token체크용 Ctrl c Ctrl v
		
		
		JSONObject rstData = new JSONObject();
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);

    		if (!commonService.deleteAuthToken(tokenMngt)) {
    			
    			throw new ApiException("Token 정보 삭제에 실패 하였습니다.");
    		}
    		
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
	
	@PostMapping(Const.URI.SEND_HISTORY)
	public ResponseEntity<?> sendHistory(HttpServletRequest request, @RequestBody @Validated(create.class) final SrchSendHistory srchSH) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		// Token체크용 Ctrl c Ctrl v
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		// Token체크용 Ctrl c Ctrl v
		
		JSONObject rstData = new JSONObject();
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);

    		ibService.isValidSrchSendHistory(srchSH);
    		
    		// 발송신청조회
    		// 
    		if (srchSH.getType().equalsIgnoreCase("03")) {
    			
    			rstData.put("list", ibService.getSendHistory03(srchSH));
    		//  발송조회,  포인트명세서, 자동메일
    		} else {

    			rstData.put("list", ibService.getSendHistory01(srchSH));	
    		} 
    		
    		
   		// Ctrl c Ctrl v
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
    	// Ctrl c Ctrl v
    }

	
	@PostMapping(Const.URI.SEND_MAIL)
	public ResponseEntity<?> sendMail(HttpServletRequest request, @RequestBody @Validated(create.class) final RealSendMail sendMail) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		// Token체크용 Ctrl c Ctrl v
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		// Token체크용 Ctrl c Ctrl v
		
		JSONObject rstData = new JSONObject();
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);

    		ibService.isValidRealSendMail(sendMail);
    		
    		ibService.registMail(sendMail, true);
    		
   		// Ctrl c Ctrl v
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
    	// Ctrl c Ctrl v
    }
	
	
	@PostMapping(Const.URI.RECEIVE_YN)
	public ResponseEntity<?> receiveYn(HttpServletRequest request, @RequestBody @Validated(create.class) final ListReceiveYn listReceiveYn) {
		
		if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)){ 
			return new ResponseEntity<>(getFailResult("접근하신 서버는 배치모드 입니다." ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);    
		}
		
		// Token체크용 Ctrl c Ctrl v
		String aimMsg = (String) request.getAttribute(Const.AIM);
		request.setAttribute(Const.AIM, null);
		// Token체크용 Ctrl c Ctrl v
		
		JSONObject rstData = new JSONObject();
    	try {
    		
    		if (!ApiUtils.isNull(aimMsg)) {

    			throw new ApiException(aimMsg);
    		}
    		
    		inspectApiMsg(request);
    		
    		if (listReceiveYn.getListReceiveYn().size() > 100) {
    			
    			throw new ApiException("최대 100건까지 등록 가능 합니다. [" +listReceiveYn.getListReceiveYn().size() + "건]" );
    		}
    		
    		commonService.receiveYn(listReceiveYn);
    		
   		// Ctrl c Ctrl v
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
    	// Ctrl c Ctrl v
    }
}
