package com.uracle.emsapbc.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 발송보고용
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DailyReport {
	
	protected String map0;
     
	protected String map1;
	
	protected String map2;
	
	protected String map3;
	
	protected String map4;
	
	protected String userId;
	
	protected String userNm;
	
	protected String userEm;
	

}
