package com.uracle.emsapbc.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 품질측정 데이터 테이블 Vo
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiSrvrInfo {
	
	 protected String fixed;
     protected String srvrId;
     protected String srvrIp;
     protected String chkTm;

}
