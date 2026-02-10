/**
 * 작성자 : 김준희
 * 작성일시 : 2021.07.07
 * 설명 :설 정 정보 조회를 위한 Utility이다.
 * /WEB-INF/config/properties/ums.properties
 */ 
package com.uracle.emsapbc.common;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.context.support.MessageSourceAccessor;

public class PropertiesUtil {
	
	private MessageSourceAccessor msa;
	
	public void setPropertiesSourceAccessor(MessageSourceAccessor msa){
		this.msa = msa;
	}
	
	public String getProperty(String key){
		String propStr = msa.getMessage(key).trim();
		return jvmCheck(propStr);
	}
	
	public String getProperty(String key, Object[] objs){
		String propStr = msa.getMessage(key, objs, Locale.getDefault()).trim();
		return jvmCheck(propStr);
	}
	
	public String jvmCheck(String data) {
		String result = data;
		
		// ${} 형태의 패턴을 찾기 위한 정규 표현식
		Pattern pattern = Pattern.compile("\\$\\{([^}]+)\\}");
		Matcher matcher = pattern.matcher(data);
		StringBuffer sb = new StringBuffer();
		boolean isCheck = false;
		while (matcher.find()) {
			isCheck = true;
			String propertyKey = matcher.group(1);  // ${} 안에 있는 key 추출
			String propertyValue = System.getProperty(propertyKey);
			
			// 만약 JVM에서 해당 속성을 찾지 못하면
			if (propertyValue == null) {
				propertyValue = "";
			}
			
			matcher.appendReplacement(sb, propertyValue);
		}
		matcher.appendTail(sb);  // 나머지 부분을 추가
		
		if (isCheck) {
			result = sb.toString();
		}
		
		return result;
	}
	
}
