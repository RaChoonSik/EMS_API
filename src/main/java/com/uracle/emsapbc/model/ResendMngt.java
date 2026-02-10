package com.uracle.emsapbc.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 재발송관리 테이블 Vo
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResendMngt {
	
	protected String segNo;
     
	protected String bizKey;

	protected String regDt;
    
	protected String regId;
    
	protected String resendDt;
    
	protected String resendYn;
	
	protected String taskNo;

}
