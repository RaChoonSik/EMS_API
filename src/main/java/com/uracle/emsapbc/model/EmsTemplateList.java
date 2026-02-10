package com.uracle.emsapbc.model;


import java.lang.reflect.Field;

import org.springframework.util.ObjectUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.common.Const;

import lombok.Getter;
import lombok.Setter;

/**
 * EMS 서식 정보 조회
 */

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmsTemplateList {
	
	 protected String no;
	 protected String taskNo;
     protected String taskNM;
     protected String sendRepeat;
     protected String mailTitle;
     protected String useSystem;
	
     @Setter
     @Getter
     @JsonIgnoreProperties(ignoreUnknown = true)
     public static class Search {
    	 
    	 protected String taskNo;
         protected String taskNM;
         protected String sendRepeat;
         protected String mailTitle;
         protected String startCnt;
         protected String limitCnt;
         protected String useSystem;
         
     	//Null 체크 로직
         public boolean isNullable() throws ApiException {
        	 boolean isNull = true;
     			Field[] fields = this.getClass().getDeclaredFields();
     			for (Field field : fields) {
     					field.setAccessible(true);
     					Object value;
     					try {
     						value = field.get(this);
     						if(!ObjectUtils.isEmpty(value)) {
     							isNull = false;
     						}
     					} catch (IllegalArgumentException e) {
     						throw new ApiException(Const.EMS_TEMPLATE_ERROR.ILLEGAL_ARGUMENT + Const.API_ERROR_DELIMITER + "잘못된 타입의 파라미터입니다.");

     					} catch (IllegalAccessException e) {
     						throw new ApiException(Const.EMS_TEMPLATE_ERROR.CANNOT_ACCESS_FIELD + Const.API_ERROR_DELIMITER + "파라미터에 접근할 수 있는 권한이 없습니다.");
     					}
     			}
        	 return isNull;
         }
     }
     
     @Setter
     @Getter
     @JsonIgnoreProperties(ignoreUnknown = true)
     public static class TemplateList {
    		
    	 protected String no;
    	 protected String taskNo;
         protected String taskNM;
         protected String sendRepeat;
         protected String mailTitle;
         protected String useSystem;
     }
     
     @Setter
     @Getter
     @JsonIgnoreProperties(ignoreUnknown = true)
     public static class TemplateDetail {
    	 protected String contFile;
     }
     
}
