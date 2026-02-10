package com.uracle.emsapbc.model.outbound.eaiHeader;


import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter @Setter
public class SampleCompany0{
    
	/**
	 * 각 사의 EAI HEADER 구현 클래스
	 * DB로 어떻게 해보려 했는데, 잘 왼됨.죄송....lsw
	 * 고객사의 EAI정의에 따라 멤버변수 만들고 세팅 하시고, 
	 * 전문에 태우기 전에 toStringJson실행.
	 * 
	 * 
	 */
	// 기능코드
	private String funcId;
	// 송신측코드
	private String sendDprtCd;
	// 수신측코드
	private String receiveDprtCd;
    
    public String toStringJson() {
        return ReflectionToStringBuilder.toString(this, ToStringStyle.JSON_STYLE, true, false);
   }

   public String toString() {
	   return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
   }

}
