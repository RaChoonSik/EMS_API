package com.uracle.emsapbc.base;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.model.ApiLog;
import com.uracle.emsapbc.service.CommonService;

@Component
@WebFilter(filterName = "Filter", urlPatterns = { "/api/*" })
public class LoggingFilter implements Filter{
    
	/**
	 * API LOG 저장 여부
	 */
    @Value("${api.log.yn}")
    protected String logYn;
	
    @Autowired
    private CommonService commonService;
	
	final static private Logger log = LoggerFactory.getLogger(LoggingFilter.class);
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
	    ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper((HttpServletRequest) request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper((HttpServletResponse) response);

        long start = System.currentTimeMillis();
        chain.doFilter(requestWrapper, responseWrapper);
        long end = System.currentTimeMillis();
        String reqVal = getRequestBody(requestWrapper);
        String respVal = getResponseBody(responseWrapper);
        log.debug("\n" +
                        "[REQUEST] {} - {} {} - {}\n" +
                        "Headers : {}\n" +
                        "Request : {}\n" +
                        "Response : {}\n",
                ((HttpServletRequest) request).getMethod(),
                ((HttpServletRequest) request).getRequestURI(),
                responseWrapper.getStatus(),
                (end - start) / 1000.0,
                getHeaders((HttpServletRequest) request),
                reqVal, respVal);
        try {
        	if (logYn.equalsIgnoreCase(Const.YN.YES)) {
            	ApiLog logdata = new ApiLog();
            	logdata.setTransDt((ApiUtils.getLongTimeP17String() + Math.random()).substring(0,29));
            	logdata.setUri(((HttpServletRequest) request).getRequestURI());
            	logdata.setReqVal(reqVal);
            	logdata.setRespVal(respVal);
            	
    			commonService.recordApiLog(logdata);        		
        	}
		} catch (Exception e) {

			;
		}
	}

   private Map getHeaders(HttpServletRequest request) {
        Map headerMap = new HashMap<>();

        Enumeration headerArray = request.getHeaderNames();
        while (headerArray.hasMoreElements()) {
            String headerName = (String) headerArray.nextElement();
            headerMap.put(headerName, request.getHeader(headerName));
        }
        return headerMap;
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        ContentCachingRequestWrapper wrapper = WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
        String characterCd = "UTF-8";
        if (wrapper != null) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                try {
                    //return new String(buf, 0, buf.length, wrapper.getCharacterEncoding());
                	return new String(buf, 0, buf.length, characterCd);
                } catch (UnsupportedEncodingException e) {
                    return " - ";
                }
            }
        }
        return " - ";
    }

    private String getResponseBody(final HttpServletResponse response) throws IOException {
        String payload = null;
        ContentCachingResponseWrapper wrapper =
                WebUtils.getNativeResponse(response, ContentCachingResponseWrapper.class);
        String characterCd = "UTF-8";
        if (wrapper != null) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
//                payload = new String(buf, 0, buf.length, wrapper.getCharacterEncoding());
            	payload = new String(buf, 0, buf.length, characterCd);
                wrapper.copyBodyToResponse();
            }
        }
        return null == payload ? " - " : payload;
    }

	@Override
	public void destroy() {

	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {

	}

}

