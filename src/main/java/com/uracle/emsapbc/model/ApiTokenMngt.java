package com.uracle.emsapbc.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * API키 관리 테이블 Vo
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiTokenMngt {
	
	 protected String token;
     protected String useYn;
     protected String regDate;
     protected String tokenExpiredDate;
     protected String transKey;
}
