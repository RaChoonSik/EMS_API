package com.uracle.emsapbc.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmsTemplate {	
	private String taskNo;           // 전체 기본값:
	private String aliasNo;          // NEO_TASK_ALIAS 기본값: TASK_NO
	private String mailFromNm;       // NEO_TASK 기본값:
	private String replyToEm;        // NEO_TASK 기본값: MAIL_FROM_EM
	private String returnEm;         // NEO_TASK 기본값: MAIL_FROM_EM
	private String taskNm;           // NEO_TASK 기본값: 서식명
	private int attCnt;              // NEO_TASK 기본값: 0
	private String sendRepeat;       // NEO_TASK 기본값: 000
	private int respLog;             // NEO_TASK 기본값: application.properties : api.template.resp.day
	private int socketTimeout;       // NEO_TASK 기본값: 0
	private String connPerCnt;       // NEO_TASK 기본값: 0
	private int retryCnt;            // NEO_TASK, NEO_SUBTASK 기본값: 0
	private String regDt;            // NEO_TASK, NEO_TASK_FILE 기본값: 입력일시처리
	private String segNo;            // NEO_TASK 기본값:
	private String campNo;           // NEO_TASK 기본값: application.properties : api.template.campno
	private String status;           // NEO_TASK, NEO_SUBTASK 기본값: 000
	private int sendUnitCost;        // NEO_TASK 기본값: 0
	private String contFlPath;       // NEO_TASK 기본값:
	private String contTy;           // NEO_TASK 기본값: 000
	private String mailFromEm;       // NEO_TASK 기본값:
	private String channel;          // NEO_TASK, NEO_SUBTASK 기본값: 000
	private String recoStatus;       // NEO_TASK 기본값: 000
	private String nmMerge;          // NEO_TASK 기본값: ${NAME}
	private String campTy;           // NEO_TASK 기본값: 000
	private int deptNo;              // NEO_TASK 기본값:
	private String mailTitle;        // NEO_TASK 기본값:
	private String regId;            // NEO_TASK, NEO_TASK_FILE 기본값: USER_ID
	private String respYn;           // NEO_TASK 기본값: application.properties : api.template.resp.yn
	private String linkYn;           // NEO_TASK 기본값: Y
	private String upId;             // NEO_TASK, NEO_TASK_FILE 기본값: USER_ID
	private String userId;           // NEO_TASK 기본값:
	private String upDt;             // NEO_TASK, NEO_TASK_FILE 기본값: 입력일시처리
	private String targetGrpTy;      // NEO_TASK 기본값: 000
	private String attachFileChkYn;  // NEO_TASK 기본값: N
	private String bodyChkYn;        // NEO_TASK 기본값: N
	private String imgChkYn;         // NEO_TASK 기본값: N
	private String prohibitChkTyp;   // NEO_TASK 기본값: 000
	private String secuMailChkYn;    // NEO_TASK 기본값: N
	private String mailTy;           // NEO_TASK 기본값: REAL
	private String secuMailYn;       // NEO_TASK 기본값:
	private String norAttachYn;      // NEO_TASK 기본값: N
	private String unsubscrUseYn;    // NEO_TASK 기본값: N
	private String callTaskCd;       // NEO_TASK 기본값: 00
	private String sendTy;           // NEO_TASK 기본값: 01: 실시간, 02: 실시간배치
	
	//NEO_SUBTASK
	private String subTaskNo;        // NEO_SUBTASK 기본값: TASK_NO
	private String sendDt;           // NEO_SUBTASK 기본값: 000000000000
	private String workStatus;       // NEO_SUBTASK 기본값: 000
	private String respEndDt;        // NEO_SUBTASK 기본값: 계산해서 입력
	private String rtyTyp;           // NEO_SUBTASK 기본값: 000

	//NEO_TASK_FILE
	private String contFile;         // NEO_TASK_FILE 기본값:
	private String compressYn;       // NEO_TASK_FILE 기본값: N
	private int contFlSize;          // NEO_TASK_FILE 기본값:
	private String bodyQuery;        // NEO_TASK_FILE 기본값:
	private String cover;            // NEO_TASK_FILE 기본값:
	private String passwordInput;    // NEO_TASK_FILE 기본값:
}

