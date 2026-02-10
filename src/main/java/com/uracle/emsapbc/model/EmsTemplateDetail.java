package com.uracle.emsapbc.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * EMS 서식 정보 조회
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmsTemplateDetail {
	
	 protected String contFile;
     
     @Setter
     @Getter
     @JsonIgnoreProperties(ignoreUnknown = true)
     public static class Search {
    	 
    	 protected String taskNo;
     }
     
}
