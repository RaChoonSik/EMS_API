package com.uracle.emsapbc.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 발송이력 검색용 Vo
 */
@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SrchSendHistory {
	
	// 검색 타입 01-포인트명세서 01-자동메일 03 : 발송신청조회 04 : 수신확인 조회 05: 발송조회
	protected String type; 
	
	// 검색 시작일 YYYYMMDD
	protected String from;
	
	// 검색 종료일 YYYYMMDD
	protected String to;
	
	// 검색 조건 1. 멤버스 고객번호 2. 이름 3. email
	protected String select;
	
	protected String ordering="DESC";
	
	// 검색어
	protected String srchText;
	
    protected String startCnt;
    
    protected String limitCnt;
}
