package com.uracle.emsapbc.base.dto;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.json.simple.JSONObject;



public class ResultDto<T> {
	private String resultcode;
	private String resultmessage;
	private JSONObject data;

	public JSONObject getData() {
		return data;
	}
	public ResultDto setData(JSONObject data) {
		this.data = data;
		 return this;
	}

    public String getResultcode() {
		return resultcode;
	}
	public ResultDto setResultcode(String resultcode) {
		this.resultcode = resultcode;
		return this;
	}
	public String getResultmessage() {
		return resultmessage;
	}
	public ResultDto setResultmessage(String resultmessage) {
		this.resultmessage = resultmessage;
		return this;
	}
	public String toStringJson() {

    	return ReflectionToStringBuilder.toString(this, ToStringStyle.JSON_STYLE, true, false);
    }
    @Override
    public String toString() {
 	   return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
    }
}
