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
public class OggData {
	
	 protected String bizkey;
     protected String memberId;
     protected String sendTime;
     protected String deliverTime;
     protected String clickTime;
     protected String opentime;
     protected String errorCode;
}
