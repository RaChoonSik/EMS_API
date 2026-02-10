package com.uracle.emsapbc.base;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;

import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.service.CommonService;

import lombok.extern.slf4j.Slf4j;



@Configuration
@Slf4j
public class ApiInterceptor implements HandlerInterceptor {

	/*
	 *# API 사용 모드# A : API , B : Batch 
	 */
    @Value("${api.exeMode}")
    private String apiExeMode;
	
    @Value("${api.server.id}")
    private String apiServerId;
    
	@Value("${token.use.yn}")			
    private String tokenUseYn;
    
	@Autowired
	private CommonService commonService;
    
    /**
     * 전처리
     */
    @Override
    public boolean preHandle(HttpServletRequest request, 
    		HttpServletResponse response, 
    		Object obj) throws Exception {
    	
    	// Api실행모드를 보고 처리를 실행할지 결정.
    	if (!apiExeMode.equalsIgnoreCase(Const.ApiExeMode.BATCH)) {
       		try {

       	    	String uri = request.getRequestURI();
       	    	if (uri.contains(Const.URI.GET_AUTH_TOKEN)) {
       	    		
       	    		return Boolean.TRUE;
       	    	}       			

       			// 인증 처리
    			if (tokenUseYn.equalsIgnoreCase(Const.YN.YES) 
    					&& inspectAuth(request)) {
    				return Boolean.TRUE;
    			}
    			
    		} catch (ApiException e) {
    			
    			request.setAttribute(Const.AIM, e.getMessage());
    			//throw new ApiException(e.getMessage());
    			return Boolean.TRUE;
    			//return new ResponseEntity<>(getFailResult(e.getMessage() ,HttpStatus.OK.value() , new JSONObject()), HttpStatus.OK);        	
    			
    		} catch (Exception e) {
    			log.error("InBound용 초기 기동 실패 {}", e.getMessage());
    			
    			return Boolean.FALSE;
    		}
        	
       		return Boolean.TRUE;
    	} else {
    		
        	String url = request.getRequestURI();
        	
        	if (!url.equalsIgnoreCase(Const.NO_ACCESS) 
        			&& !url.equalsIgnoreCase(Const.NO_API)
        			&& !url.equalsIgnoreCase(Const.ERROR_API)) {
        		
        		request.getRequestDispatcher(Const.NO_ACCESS).forward(request, response);
        	}
    		
    		return Boolean.FALSE;
    	}  

    }
    
    
   
    
    private boolean inspectAuth(HttpServletRequest request) throws Exception {
    	
    	String token = request.getHeader(Const.TOKEN);
    	
    	if (ApiUtils.isNull(token)) {
    		throw new ApiException(Const.TOKEN_ERROR.NO_TOKEN_INHEADER + Const.API_ERROR_DELIMITER + "헤더에 토큰이 포함되어 있지 않습니다.");
    	}
    	boolean rst = commonService.isValidToken(token);

    	return rst;
    }

    
    @SuppressWarnings({ "deprecation", "unused" })
	private String getRequestValue(HttpServletRequest request, String key) throws Exception {

    	String rtnVal = "";
    	JSONObject jObject;
		try {
			String requestStr = IOUtils.toString(request.getInputStream());
			jObject = new JSONObject(requestStr);
			rtnVal = jObject.getString(key);
		} catch (Exception e) {
			;
		}

    	return rtnVal;
    }    
}
