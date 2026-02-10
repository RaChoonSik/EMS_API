package com.uracle.emsapbc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendHistory03 {


		private int rnum;
		private String cno;
		private String mailNm;
		private String custNm;
		private String custEm;
		private String regDt;
}
