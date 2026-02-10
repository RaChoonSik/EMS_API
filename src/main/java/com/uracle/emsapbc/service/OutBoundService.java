package com.uracle.emsapbc.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.uracle.emsapbc.base.service.BaseService;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.model.outbound.OutBoundResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OutBoundService extends BaseService {
    
	
    /**
	* OB Proxy Server 사용
	* */
    @Value("${api.ob.proxy.useYn}")
    private String proxyYn;
    
    /**
	* OB Proxy Server IP
	* */
    @Value("${api.ob.proxy.ip}")
    private String proxyIp;
    
    /**
	* OB Proxy Server Port
	* */
    @Value("${api.ob.proxy.port}")
    private int proxyPort;
    
	
	/**
	 * OutBound 전문 송신 서비스 (HTTP)
	 * 
	 * @param targetUrl
	 * @param parameters
	 * @throws Exception
	 */
    public OutBoundResponse sendTelegram(String targetUrl, String httpsYn ,String eaiHeaderKey , String headerData ,String payloadData) 
    		throws Exception {
    	
    	URL url= new URL(targetUrl);

    	HttpsURLConnection cons = null;
    	HttpURLConnection con = null;

    	OutBoundResponse rtnObj = new OutBoundResponse();
    	StringBuffer response = new StringBuffer();
    	
    	log.info("[" + targetUrl + "]로 접속합니다.");
		
		try {
	    	
	    	int responseCode;
	    	BufferedReader in;
	    	if (httpsYn.equalsIgnoreCase(Const.YN.YES)) {
	    		
		    	if (proxyYn.equalsIgnoreCase("Y")) {
					
					Proxy proxy = initProxy(proxyIp, proxyPort);
					cons = (HttpsURLConnection) url.openConnection(proxy);
				} else {
					
					cons = (HttpsURLConnection) url.openConnection();
				} 
	    		
				cons.setRequestMethod("POST"); // HTTP POST 메소드 설정 
				cons.setRequestProperty("User-Agent", "Mozilla/5.0"); 
				cons.setRequestProperty("Content-Type", "application/json; utf-8");
				cons.setDoOutput(true); // POST 파라미터 전달을 위한 설정 
				
				if (!ApiUtils.isNull(eaiHeaderKey)) {
					cons.setRequestProperty(eaiHeaderKey, headerData);	
				}
				
				// Send post request 
				OutputStreamWriter wr = new OutputStreamWriter(cons.getOutputStream(), "UTF-8");
				
				wr.write(payloadData);
				wr.flush(); 
				wr.close(); 
				responseCode = cons.getResponseCode();

				log.info("[" + targetUrl + "] 접속(HTTP) ResponseCode : " + responseCode);
				
				if (responseCode != Integer.parseInt(Const.ResultCode.SUCCESS)) {
					
					throw new Exception(String.valueOf(responseCode));
				}
				
				in = new BufferedReader(new InputStreamReader(cons.getInputStream())); 
	    		
	    	} else {

		    	if (proxyYn.equalsIgnoreCase("Y")) {
					
					Proxy proxy = initProxy(proxyIp, proxyPort);
					con = (HttpURLConnection) url.openConnection(proxy);
				} else {
					
					con = (HttpURLConnection) url.openConnection();
				} 

	    		con.setRequestMethod("POST"); // HTTP POST 메소드 설정 
				con.setRequestProperty("User-Agent", "Mozilla/5.0"); 
				con.setRequestProperty("Content-Type", "application/json; utf-8");
				con.setDoOutput(true); // POST 파라미터 전달을 위한 설정 
				
				if (!ApiUtils.isNull(eaiHeaderKey)) {
					con.setRequestProperty(eaiHeaderKey, headerData);	
				}
				
				
				// Send post request 
				OutputStreamWriter wr = new OutputStreamWriter(con.getOutputStream(), "UTF-8");
				
				wr.write(payloadData);
				wr.flush(); 
				wr.close(); 
				responseCode = con.getResponseCode();
				
				log.info("[" + targetUrl + "] 접속(HTTP) ResponseCode : " + responseCode);
				
				if (responseCode != Integer.parseInt(Const.ResultCode.SUCCESS)) {
					
					throw new Exception(String.valueOf(responseCode));
				}
				
				in = new BufferedReader(new InputStreamReader(con.getInputStream())); 				
	    		
	    	}
			

			String inputLine; 
			
			while ((inputLine = in.readLine()) != null) { 
				response.append(inputLine); 
			} 
			in.close();
			
			rtnObj = this.setOutBoundMsg(responseCode, response.toString());

		} catch (Exception e) {
			
			log.error("[" + targetUrl + "]로 접속중 예외상황입니다. HTTP :" + e);
			throw e;
		} finally {
			
			if (con != null) {
				con.disconnect();
			}
			if (cons != null) {
				cons.disconnect();
			}			
		}
		
		log.info("[" + targetUrl + "]로 접속종료합니다.");
    	
		return rtnObj;
    }

    
	private Proxy initProxy(String ip, int port) { 
		
		return new Proxy(Proxy.Type.HTTP, new InetSocketAddress(ip, port)); 
	}
	
	private OutBoundResponse setOutBoundMsg(int responseCode, String code) {
		
		OutBoundResponse rtnObj = new OutBoundResponse();
		
		String rtnCd = "";
		// HTTP
		if (!ApiUtils.isNull(code)) {
			if (!ApiUtils.isNull((String) ApiUtils.stringToJson(code).get("code"))) {
				
				rtnCd = (String) ApiUtils.stringToJson(code).get("code");
			} else {
				
				rtnCd = (String) ApiUtils.stringToJson(code).get("CODE");
			}
		// ITN
		} else {
			
			// ITN의 경우 소규모사업체 대상이어서  responseCode를 요구 하지 않는 방침 이므로, responseCode =200의 경우 성공으로 상정한다.
			if (responseCode == 200) {
				rtnCd = Const.OutBoundResponseCode.OK;
			} else {
				rtnCd = Const.OutBoundResponseCode.FAIL;
			}
		}
        
		rtnObj.setResponseCode(responseCode);
		rtnObj.setCode(rtnCd);
		
		return rtnObj;
		
	}
}
