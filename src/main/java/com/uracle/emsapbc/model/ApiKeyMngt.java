package com.uracle.emsapbc.model;


import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * API키 관리 테이블 Vo
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiKeyMngt {
	
	@NotNull
	protected String transKey;
     
	protected String systemId;

	protected String userId;
    
	protected String issuedDate;
    
	protected String keyExpiredDate;
    
	protected String tokenExpiredPeriod;

}
