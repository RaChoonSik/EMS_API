package com.uracle.emsapbc.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmsSegment {
	private String segNo;
	private String segNm;
	private String createTy; //기본값 002
	private String mergeKey;
	private String mergeCol;
	private String serviceGb;
	private int totCnt; // 기본값 0
	private String regDt;
	private String status;  // 기본값 000 
	private String regId;
	private String upId;
	private String userId;
	private String dbConnNo;
	private String upDt;
	private String query;
	private String decode; // 기본값 N
	private int deptNo;
	private String updateQuery;
	private String segType; // 기본값 REAL
	private String previewQuery;
	private String resultviewQuery;
	private String realQuery;

}
