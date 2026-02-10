package com.uracle.emsapbc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendHistory01 {


		private int rnum;
		private String mailType;
		private String cno;
		private String mailNm;
		private String custNm;
		private String custEm;
		private String sendDt;
		private String openTime;
		private String sendStatus;
		private String sendMsg;
		private String taskNo;
		private String planUserId;
}
