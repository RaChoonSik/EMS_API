package com.uracle.emsapbc.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.base.service.BaseService;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.base.util.SnowflakeUUID;
import com.uracle.emsapbc.dao.InBoundDao;
import com.uracle.emsapbc.model.RealSendMail;
import com.uracle.emsapbc.model.SendHistory01;
import com.uracle.emsapbc.model.SendHistory03;
import com.uracle.emsapbc.model.SrchSendHistory;
import com.uracle.emsapbc.model.EmsSegment;
import com.uracle.emsapbc.model.EmsTemplate;

import com.uracle.emsapbc.base.util.HtmlVariableParser;
import com.uracle.emsapbc.base.util.HtmlVariableParser.ParseResult;

import kr.co.sict.crypto.EncryptAccUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class InBoundService extends BaseService {

	@Autowired 
	private InBoundDao inDao;
	
	/**
	 * 이메일 주소 및 이름 암복호화 여부
	 */
	@Value("${api.email.encry}")  
    private String emailEncry;
	
	/**
	 * HTML 컨텐츠가 통으로 들어오는 경우의 서식코드
	 */
    @Value("${api.content.html}")
    private String apiContentHtml;
    
	/**
	 * HTML 컨텐츠 업로드 경로
	 */
    @Value("${api.template.upload.path}")
    private String apiTemplateUploadPath;
    
	/**
	 * 메일 수신 여부 확인 종료 체크 여부 
	 */
    @Value("${api.template.respyn}")
    private String apiTemplateRespyn;
    
	/**
	 * 메일 수신 여부 확인 종료 기한 day 
	 */
    @Value("${api.template.resplog}")
    private String apiTemplateResplog;
    
	/**
	 * 메일 수신 확인 URL 
	 */
    @Value("${api.template.response.url}")
    private String apiTemplateResponseUrl;
    
	/**
	 * 기본 DB 연결 번호 
	 */
    @Value("${api.template.db.conn.no}")
    private String apiTemplateDbConnNo;
    
	/**
	 * 리스트성 API최대 출력건수
	 */
	@Value("${api.list.max}")
	protected String limitCnt;
	
	
	public boolean isValidSrchSendHistory(SrchSendHistory  srch) throws Exception {
		
		String sType = srch.getType(); 
		
		// 검색 시작일 YYYYMMDD
		String sFrom = srch.getFrom();
		
		// 검색 종료일 YYYYMMDD
		String sTo = srch.getTo();
		
		// 검색 조건 1. 멤버스 고객번호 2. 이름 3. email
		String sSelect = srch.getSelect();
		
		// 검색어
		String sSrchText = srch.getSrchText();	
		
		
		if (ApiUtils.isNull(sType)) {
			
			throw new ApiException(Const.SEND_HISTORY.STYPE_NULL + Const.API_ERROR_DELIMITER + "검색Type을 입력하여주세요.");
		}
		
		if (ApiUtils.isNull(sFrom) 
				&& ApiUtils.isNull(sTo)
				&& ApiUtils.isNull(sSelect)
				&& ApiUtils.isNull(sSrchText)) {
			
			throw new ApiException(Const.SEND_HISTORY.ALL_NOTHING + Const.API_ERROR_DELIMITER + "검색조건을 입력하여주세요.");
		}
		
		if ( (!ApiUtils.isNull(sFrom) && ApiUtils.isNull(sTo)) 
				|| (ApiUtils.isNull(sFrom) && !ApiUtils.isNull(sTo))) {
			
			throw new ApiException(Const.SEND_HISTORY.SPERIOD_NULL + Const.API_ERROR_DELIMITER + "검색기간을 정확히입력하여주세요.");
		}
			
			
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMdd", java.util.Locale.KOREA);
		
    	try {
    		
			formatter.parse(sFrom);
			formatter.parse(sTo);
		} catch (java.text.ParseException e) {
			throw new ApiException(Const.SEND_HISTORY.SPERIOD_FORMAT + Const.API_ERROR_DELIMITER + "검색기간의 포맷이 잘못되었습니다. 포맷 : yyyyMMdd");
		}			
		
		return Boolean.TRUE;
	}
	
	public List<SendHistory01> getSendHistory01(SrchSendHistory  srch) throws Exception {
		
		if (ApiUtils.isNull(srch.getStartCnt())) {
			srch.setStartCnt("0");
		}
		srch.setLimitCnt(limitCnt);
		if((srch.getStartCnt() != null && !srch.getStartCnt().chars().allMatch(Character::isDigit))) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.INVALID_PARAMETER_STARTCNT + Const.API_ERROR_DELIMITER + "시작 번호 값이 유효하지 않습니다.");
		}
		
		if (srch.getOrdering().equalsIgnoreCase("A")) {
			srch.setOrdering("ASC");
		} else {
			srch.setOrdering("DESC");
		}
		
		List<SendHistory01> rawSrchList = inDao.getSendHistory01(srch);
		List<SendHistory01> srchList = new ArrayList<SendHistory01>();
		
		if(!rawSrchList.isEmpty()) { 
			for(SendHistory01 history :  rawSrchList) {
				
				history.setCustNm(EncryptAccUtil.decrypt(history.getCustNm()));
				history.setCustEm(EncryptAccUtil.decrypt(history.getCustEm()));
				srchList.add(history);
			}
		} else {
			
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.NO_DATA + Const.API_ERROR_DELIMITER + "해당되는 데이터가 없습니다.");
		}
	
		return srchList;
		
	}

	public List<SendHistory03> getSendHistory03(SrchSendHistory  srch) throws Exception {
		
		if (ApiUtils.isNull(srch.getStartCnt())) {
			srch.setStartCnt("0");
		}
		srch.setLimitCnt(limitCnt);
		if((srch.getStartCnt() != null && !srch.getStartCnt().chars().allMatch(Character::isDigit))) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.INVALID_PARAMETER_STARTCNT + Const.API_ERROR_DELIMITER + "시작 번호 값이 유효하지 않습니다.");
		}
		
		List<SendHistory03> rawSrchList = inDao.getSendHistory03(srch);
		
		List<SendHistory03> srchList = new ArrayList<SendHistory03>();
		
		if (!rawSrchList.isEmpty()) {

			for(SendHistory03 history :  rawSrchList) {
				
				history.setCustNm(EncryptAccUtil.decrypt(history.getCustNm()));
				history.setCustEm(EncryptAccUtil.decrypt(history.getCustEm()));				
				srchList.add(history);
			}
		} else {

			throw new ApiException(Const.EMS_TEMPLATE_ERROR.NO_DATA + Const.API_ERROR_DELIMITER + "해당되는 데이터가 없습니다.");
		}
	
		return srchList;
		
	}
	
	/*
	public boolean isValidRealSendMail(RealSendMail sendMail) throws Exception {
		
		String cno  = sendMail.getCno();
		String name = sendMail.getName();
		String email = sendMail.getEmail();
		String taskNo = sendMail.getTaskNo();
		String bizkey = sendMail.getBizkey();
		
		String msg = "";
		if (ApiUtils.isNull(cno)) {
			
			msg = "[cno]" + Const.REAL_SENDMAIL.NO_REQ_STAT;
		}
		
		if (ApiUtils.isNull(name)) {
			
			msg = msg.concat("[name]" + Const.REAL_SENDMAIL.NO_REQ_STAT);
		}		

		if (ApiUtils.isNull(email)) {
			
			msg = msg.concat("[email]" + Const.REAL_SENDMAIL.NO_REQ_STAT);
		}
		
		if (ApiUtils.isNull(taskNo)) {
			
			msg = msg.concat("[taskNo]" + Const.REAL_SENDMAIL.NO_REQ_STAT);
		}	
		
		if (ApiUtils.isNull(bizkey)) {
			
			msg = msg.concat("[bizkey]" + Const.REAL_SENDMAIL.NO_REQ_STAT);
		}	
		
		if (inDao.chkRealSegmentData(sendMail) == 1) {
			msg = msg.concat("[bizkey]" + Const.REAL_SENDMAIL.DUP_BIZKEY_STAT);
			throw new ApiException(Const.REAL_SENDMAIL.DUP_BIZKEY + Const.API_ERROR_DELIMITER + msg);
		}
		
		if (!msg.isEmpty()) {
			
			throw new ApiException(Const.REAL_SENDMAIL.NO_REQ + Const.API_ERROR_DELIMITER + msg);	
		}
		if (!ApiUtils.isValidEmail(email)) {

			throw new ApiException(Const.REAL_SENDMAIL.NO_EMAIL + Const.API_ERROR_DELIMITER + "[email]이 형식에 맞지 않습니다.");	
		}		
		
		
		return Boolean.TRUE;
	}
	*/
	public boolean isValidRealSendMail(RealSendMail sendMail) throws Exception {

		String id = sendMail.getId();
	    String name = sendMail.getName();
	    String email = sendMail.getEmail();
	    String bizkey = sendMail.getBizkey();
	    String aliasno = sendMail.getAliasno();
	    String contents = sendMail.getContents();
	    String sendName = sendMail.getSendname();
	    String sendEmail = sendMail.getSendemail();
	    String subject = sendMail.getSubject();
	    
	    
	    // 추가된 필드들 (RealSendMail 클래스에 해당 필드들이 선언되어 있어야 합니다)
	    Map<String, Object> metadata = sendMail.getMetadata();
	    List<Map<String, Object>> itemlist = sendMail.getItemlist();
	    int totcnt = 0;
	    try {
	        totcnt = Integer.parseInt(sendMail.getTotcnt());
	    } catch (Exception e) {
	        totcnt = 0;
	    }

	    StringBuilder msg = new StringBuilder();

	    // 1. 기본 필수값 체크
	    if (ApiUtils.isNull(id)) {
	        msg.append("[id]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(name)) {
	        msg.append("[name]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(email)) {
	        msg.append("[email]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(bizkey)) {
	        msg.append("[bizkey]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    // 2. 중복 Bizkey 체크 
	    if (inDao.chkRealSegmentData(sendMail) == 1) {
	        msg.append("[bizkey]").append(Const.REAL_SENDMAIL.DUP_BIZKEY_STAT);
	        throw new ApiException(Const.REAL_SENDMAIL.DUP_BIZKEY + Const.API_ERROR_DELIMITER + msg.toString());
	    }

	    // 3.HTML이 컨텐츠로 인입 여부에 따른 필수값 체크 
	    if (ApiUtils.isNull(aliasno)) {
	        msg.append("[aliasno]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    } else {
	    	// 3.1 HTML이 컨텐츠로 인입
	        if (apiContentHtml.equals(aliasno)) {
	            if (ApiUtils.isNull(contents)) {
	                msg.append("[contents] HTML 전체가 들어오는 서식은 contents가 필수입니다. ");
	            } else if (!isValidHtml(contents)) { // HTML 유효성 체크 함수
	                msg.append("[contents] 올바른 HTML 형식이 아닙니다. ");
	            }
	            
	            if (ApiUtils.isNull(sendName)) msg.append("[sendName] 필수 누락. ");
	            if (ApiUtils.isNull(sendEmail)) msg.append("[sendEmail] 필수 누락. ");
	            if (ApiUtils.isNull(subject)) msg.append("[subject] 필수 누락. ");
	        } else {
		    	// 3.2.1 DATA 인입 
	    	    if (metadata == null || metadata.isEmpty()) {
	    	        msg.append("[metadata]").append(" 항목은 필수입니다.");
	    	    }
	    	    
		    	// 3.2.2 리스트 인입 
	    	    if (totcnt > 0) {
	    	        if (itemlist == null || itemlist.isEmpty()) {
	    	            msg.append("[metalist]").append(" totcnt가 1 이상일 경우 itemList는 필수입니다.");
	    	        } else if (itemlist.size() != totcnt) {
	    	            msg.append("[metalist]").append(" 전송된 데이터 개수(" + itemlist.size() + ")와 totcnt(" + totcnt + ")가 일치하지 않습니다.");
	    	        }
	    	    }
	        }
	    } 

	    // 4. 누락된 필수항목 에러 처리
	    if (msg.length() > 0) {
	        throw new ApiException(Const.REAL_SENDMAIL.NO_REQ + Const.API_ERROR_DELIMITER + msg.toString());
	    }

	    // 5. 이메일 형식 체크
	    if (!ApiUtils.isValidEmail(email)) {
	        throw new ApiException(Const.REAL_SENDMAIL.NO_EMAIL + Const.API_ERROR_DELIMITER + "[email]이 형식에 맞지 않습니다.");
	    }

	    return Boolean.TRUE;
	}
	
	// HTML 기본 유효성 검사 함수 (Jsoup 라이브러리 권장)
	private boolean isValidHtml(String html) {
	    if (html == null) return false;
	    // 아주 간단한 체크: 최소한 <> 태그 형식이 있는지 확인
	    return html.contains("<") && html.contains(">");
	}
	
	public int registMail(RealSendMail mail, boolean hasBizkey) throws Exception {
		
		if(!hasBizkey) {
			mail.setBizkey(ApiUtils.getMd5(UUID.randomUUID().toString()));
		}
		
		if("Y".equals(emailEncry)) {
			mail.setName(EncryptAccUtil.encrypt(mail.getName()));
			mail.setEmail(EncryptAccUtil.encrypt(mail.getEmail()));
		}
		
		return  inDao.insertRealSegmentData(mail);
	}
	
	public int registMailEncryptEmail(RealSendMail mail, boolean hasBizkey) throws Exception {
		
		if(!hasBizkey) {
			mail.setBizkey(ApiUtils.getMd5(UUID.randomUUID().toString()));
		}
		
		return  inDao.insertRealSegmentData(mail);
	}
	
	public boolean isValidEmsTemplate(EmsTemplate emsTemplate) throws Exception {

		String tasknm = emsTemplate.getTaskNm();
	    String mailfromnm = emsTemplate.getMailFromNm();
	    String mailfromem = emsTemplate.getMailFromEm();
	    String userid = emsTemplate.getUserId();
	    String sendty= emsTemplate.getSendTy();
	    String mailtitle = emsTemplate.getMailTitle();
	    String secureyn = emsTemplate.getSecuMailYn();
	    String contents = emsTemplate.getContFile();
	    
	    
	    StringBuilder msg = new StringBuilder();

	    // 1. 기본 필수값 체크
	    if (ApiUtils.isNull(tasknm)) {
	        msg.append("[tasknm]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(mailfromnm)) {
	        msg.append("[mailfromnm]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(mailfromem)) {
	        msg.append("[mailfromem]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(userid)) {
	        msg.append("[userid]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(sendty)) {
	        msg.append("[sendty]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(mailtitle)) {
	        msg.append("[mailtitle]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(secureyn)) {
	        msg.append("[secureyn]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    if (ApiUtils.isNull(contents)) {
	        msg.append("[contents]").append(Const.REAL_SENDMAIL.NO_REQ_STAT);
	    }
	    
	    // 2.HTML이 컨텐츠로 인입 여부에 따른 필수값 체크 
	    if (!isValidHtml(contents)) { // HTML 유효성 체크 함수
	    	msg.append("[contents] 올바른 HTML 형식이 아닙니다. ");
	    }
	    
	    // 3. 누락된 필수항목 에러 처리
	    if (msg.length() > 0) {
	        throw new ApiException(Const.REAL_SENDMAIL.NO_REQ + Const.API_ERROR_DELIMITER + msg.toString());
	    }

	    // 4. 이메일 형식 체크
	    if (!ApiUtils.isValidEmail(mailfromem)) {
	        throw new ApiException(Const.REAL_SENDMAIL.NO_EMAIL + Const.API_ERROR_DELIMITER + "[mailfromem]이 형식에 맞지 않습니다.");
	    }

	    return Boolean.TRUE;
	}	
	
	public int registTemplate(EmsTemplate emsTemplate) throws Exception {
		
		int result = 0;

		
		
		//1.TASK_NO, SEG_NO 생성 
		String uuid =  new SnowflakeUUID().nextIdToShort();
		String taskNo = "TASK." + uuid;
		String segNo = "SEG." + uuid;
		emsTemplate.setTaskNo(taskNo);
		emsTemplate.setAliasNo(taskNo);
		emsTemplate.setSegNo(segNo);
		

		//2.수신자그룹 등록 정보 생성
		EmsSegment emsSegment = new EmsSegment();
		emsSegment.setSegNo(segNo);
		emsSegment.setSegNm(emsTemplate.getTaskNm() +"수신자그룹");
		emsSegment.setCreateTy("002");
		
		ParseResult parseResult = HtmlVariableParser.parse(emsTemplate.getContFile());
		
		String simpleKeys = parseResult.getSimpleKeys(); // 오타 수정: pareResult -> parseResult
		String sqlAlias = parseResult.getSqlAlias();
		
		StringBuilder mergeKeyBuf = new StringBuilder();
		mergeKeyBuf.append("TASK_NO, MAIL_TY, SECU_MAIL_YN, SEG_NO, MAIL_TITLE, MAIL_FROM_EM, MAIL_FROM_NM, ");
		mergeKeyBuf.append("USER_ID, DEPT_NO, CAMP_NO, CAMP_TY, NOR_ATTACH_YN, SUB_TASK_NO, SEND_TEST_YN, RESP_END_DT, ");
		mergeKeyBuf.append("ID, NAME, EMAIL, ENCKEY, BIZKEY, SEND_DT, APP_UUID, ALIAS_NO, ");
		mergeKeyBuf.append("ATTACHFILE01, ATTACHFILE02, ATTACHFILE03, ATTACHFILE04, ATTACHFILE05, ");
		mergeKeyBuf.append(simpleKeys);

		String mergeKey = mergeKeyBuf.toString();
		
		StringBuilder queryBuf = new StringBuilder();
		queryBuf.append("SELECT ");
		queryBuf.append("    TASK.TASK_NO, TASK.MAIL_TY, TASK.SECU_MAIL_YN, TASK.SEG_NO, TASK.MAIL_TITLE, TASK.MAIL_FROM_EM, TASK.MAIL_FROM_NM, TASK.USER_ID, TASK.DEPT_NO, TASK.CAMP_NO, TASK.CAMP_TY, TASK.NOR_ATTACH_YN, ");
		queryBuf.append("    SUB.SUB_TASK_NO, SUB.SEND_TEST_YN, SUB.RESP_END_DT, ");
		queryBuf.append("    DATA.APP_UUID, DATA.ALIAS_NO, DATA.ATTACHFILE01, DATA.ATTACHFILE02, DATA.ATTACHFILE03, DATA.ATTACHFILE04, DATA.ATTACHFILE05, ");
		queryBuf.append(sqlAlias).append(" "); // parseResult에서 생성된 DATA.MAP1 AS ...
		queryBuf.append("FROM NEO_TASK TASK ");
		queryBuf.append("INNER JOIN NEO_SUBTASK SUB ON TASK.TASK_NO = SUB.SUB_TASK_NO ");
		queryBuf.append("INNER JOIN REAL_SEGMENT_DATA DATA ON TASK.TASK_NO = DATA.TASK_NO "); // DATAON 오타 수정
		queryBuf.append("WHERE DATA.SEND_DT BETWEEN (NOW() - INTERVAL 1 DAY) AND NOW() ");
		queryBuf.append("  AND DATA.APP_SEQ = #{appSeq} ");
		queryBuf.append("  AND DATA.APP_UUID = #{appUuid}");
		
		String query = queryBuf.toString();
		
		StringBuilder updateSqlBuf = new StringBuilder();

		updateSqlBuf.append("UPDATE REAL_SEGMENT_DATA A ");
		updateSqlBuf.append("JOIN ( ");
		updateSqlBuf.append("    SELECT ");
		updateSqlBuf.append("        T.SEND_DT, T.ALIAS_NO, T.ID, T.TASK_NO, T.BIZKEY ");
		updateSqlBuf.append("    FROM ( ");
		updateSqlBuf.append("        SELECT ");
		updateSqlBuf.append("            ROW_NUMBER() OVER (ORDER BY A.SEND_DT, A.ALIAS_NO, A.ID, A.BIZKEY) AS RN, ");
		updateSqlBuf.append("            A.SEND_DT, A.ALIAS_NO, A.ID, C.TASK_NO, A.BIZKEY ");
		updateSqlBuf.append("        FROM REAL_SEGMENT_DATA A ");
		updateSqlBuf.append("        JOIN NEO_TASK_ALIAS B ON A.ALIAS_NO = B.ALIAS_NO ");
		updateSqlBuf.append("        JOIN NEO_TASK C ON B.TASK_NO = C.TASK_NO ");
		updateSqlBuf.append("        WHERE A.SEND_DT <= CURRENT_TIMESTAMP(3) ");
		updateSqlBuf.append("          AND A.APP_SEQ = 0 ");
		updateSqlBuf.append("          AND A.APP_UUID IS NULL ");
		updateSqlBuf.append("          AND C.STATUS = '000' ");
		updateSqlBuf.append("    ) T ");
		updateSqlBuf.append("    WHERE T.RN <= #{limit} ");
		updateSqlBuf.append(") TT ");
		updateSqlBuf.append("ON  A.SEND_DT  = TT.SEND_DT ");
		updateSqlBuf.append("AND A.ALIAS_NO = TT.ALIAS_NO ");
		updateSqlBuf.append("AND A.ID       = TT.ID ");
		updateSqlBuf.append("AND A.BIZKEY   = TT.BIZKEY ");
		updateSqlBuf.append("SET ");
		updateSqlBuf.append("    A.APP_SEQ     = #{appSeq}, ");
		updateSqlBuf.append("    A.APP_UUID    = #{appUuid}, ");
		updateSqlBuf.append("    A.APP_UPDATED = CURRENT_TIMESTAMP(3), ");
		updateSqlBuf.append("    A.TASK_NO     = TT.TASK_NO ");

		String updateSql = updateSqlBuf.toString();
	 
		// 공통 SELECT 절과 JOIN 절을 변수로 빼두면 관리가 편합니다.
		String commonSelect = "SELECT TASK.TASK_NO, TASK.MAIL_TY, TASK.SECU_MAIL_YN, TASK.SEG_NO, TASK.MAIL_TITLE, "
		                    + "TASK.MAIL_FROM_EM, TASK.MAIL_FROM_NM, TASK.USER_ID, TASK.DEPT_NO, TASK.CAMP_NO, "
		                    + "TASK.CAMP_TY, TASK.NOR_ATTACH_YN, SUB.SUB_TASK_NO, SUB.SEND_TEST_YN, SUB.RESP_END_DT, "
		                    + "DATA.ID, DATA.NAME, DATA.EMAIL, DATA.ENCKEY, DATA.BIZKEY, DATA.SEND_DT, "
		                    + "DATA.APP_UUID, DATA.ALIAS_NO, " ;

		String commonFrom = "FROM NEO_TASK TASK "
		                  + "INNER JOIN NEO_SUBTASK SUB ON TASK.TASK_NO = SUB.SUB_TASK_NO "
		                  + "INNER JOIN REAL_SEGMENT_DATA DATA ON TASK.TASK_NO = DATA.TASK_NO ";

		String commonWhere = "WHERE DATA.SEND_DT = #{sendDt} "
		                   + "AND DATA.ID = #{id} "
		                   + "AND DATA.ALIAS_NO = #{aliasNo} "
		                   + "AND DATA.BIZKEY = #{bizkey}";

		// 최종 할당
		String previewQuery = commonSelect + sqlAlias + commonFrom + commonWhere;
		String resultviewQuery = commonSelect + sqlAlias +  commonFrom + commonWhere;
		
		StringBuilder realQueryBuf = new StringBuilder();

		realQueryBuf.append("SELECT ");
		realQueryBuf.append("    TASK.TASK_NO, TASK.MAIL_TY, TASK.SECU_MAIL_YN, TASK.SEG_NO, TASK.MAIL_TITLE, ");
		realQueryBuf.append("    TASK.MAIL_FROM_EM, TASK.MAIL_FROM_NM, TASK.USER_ID, TASK.DEPT_NO, TASK.CAMP_NO, ");
		realQueryBuf.append("    TASK.CAMP_TY, TASK.NOR_ATTACH_YN, ");
		realQueryBuf.append("    SUB.SUB_TASK_NO, SUB.SEND_TEST_YN, SUB.RESP_END_DT, ");
		realQueryBuf.append("    DATA.ID, DATA.NAME, DATA.EMAIL, DATA.ENCKEY, DATA.BIZKEY, DATA.SEND_DT, ");
		realQueryBuf.append("    ").append(sqlAlias).append(" ");
		realQueryBuf.append("FROM NEO_TASK TASK ");
		realQueryBuf.append("INNER JOIN NEO_SUBTASK SUB ON TASK.TASK_NO = SUB.SUB_TASK_NO ");
		realQueryBuf.append("INNER JOIN REAL_SEGMENT_DATA DATA ON TASK.TASK_NO = DATA.TASK_NO ");
		realQueryBuf.append("WHERE DATA.SEND_DT >= NOW() - INTERVAL 1 DAY ");
		realQueryBuf.append("  AND DATA.ALIAS_NO IN ( ");
		realQueryBuf.append("      SELECT ALIAS_NO ");
		realQueryBuf.append("      FROM NEO_TASK_ALIAS ");
		realQueryBuf.append("      WHERE TASK_NO = #{taskNo} ");
		realQueryBuf.append("  )");

		String realQuery = realQueryBuf.toString();
		
		emsSegment.setMergeKey(mergeKey);
		emsSegment.setMergeCol(mergeKey);
		emsSegment.setServiceGb("10");
		emsSegment.setTotCnt(0);
		emsSegment.setRegDt(ApiUtils.getLongTimeP14String());
		emsSegment.setStatus("000");
		emsSegment.setRegId(emsTemplate.getUserId());
		emsSegment.setUserId(emsTemplate.getUserId());
		emsSegment.setDbConnNo(apiTemplateDbConnNo);
		emsSegment.setQuery(query);
		emsSegment.setDeptNo(1); //user id로 dept no 가져오는것으로 변경해야함...
		emsSegment.setUpdateQuery(updateSql);
		emsSegment.setSegType("REAL");
		emsSegment.setPreviewQuery(previewQuery);
		emsSegment.setResultviewQuery(resultviewQuery);
		emsSegment.setRealQuery(realQuery); 
		
		//3.본문에 리스트가 있는 경우 추출해서 본문 쿼리 만들어줘야한다  HTML 을 읽어서 <list tags as t ><list> 라는 것이 있으면 *tag= SELECT * FROM REAL_SEGMENT_DATA_LIST 이렇게 가져와야한다  
		//여러개 일경우 각각 본문 쿼리로 만들어줘야한다
		// *rap1=SELECT ... FROM ... ;  
		// *rap2= SELECT .. .FROM ... ;
		String bodyQuery = ""; 
		emsTemplate.setBodyQuery(bodyQuery);
		
		//4.이메일 주소 이름 암호화
		emsTemplate.setMailFromEm(EncryptAccUtil.encrypt(emsTemplate.getMailFromEm()));
		emsTemplate.setMailFromNm(EncryptAccUtil.encrypt(emsTemplate.getMailFromNm()));
		
		//5. 수신확인 URL 추가
		//실시간 메일의 서식 등록이므로 수신확인 종료일자 의미 없으므로 최대로 설정함 
		emsTemplate.setRespEndDt("999999999999");
		String tmpCompose =emsTemplate.getContFile();
		int pos = tmpCompose.toLowerCase().indexOf("</body>");
		
		String strResponse = "<!--NEO__RESPONSE__START-->";
		strResponse += "<img src=\""+ apiTemplateResponseUrl +"?${RESP_END_DT}&&000&&${ID}"+
				"&&${TASK_NO}&&${SUB_TASK_NO}&&${DEPT_NO}&&${USER_ID}&&${CAMP_NO}&&${CAMP_TY}&&REAL&&${BIZKEY}&&A\" width=0 height=0 border=0>";
		strResponse += "<!--NEO__RESPONSE__END-->";

		if(pos == -1) emsTemplate.setContFile(strResponse + emsTemplate.getContFile()) ;
		else emsTemplate.setContFile( strResponse + emsTemplate.getContFile().substring(0, pos) + emsTemplate.getContFile().substring(pos));
		
		//6. 메일 작성내용 파일로 생성(파일 생성 전 디렉토리 생성 )
		String contFlPath = "content/"  + emsTemplate.getUserId() + "/" + ApiUtils.getShortDateString() + ApiUtils.getShortTimeStringHHmmss() + ".tmp";
		emsTemplate.setContFlPath(contFlPath); 
		String filePath = apiTemplateUploadPath + "/" + contFlPath;
		String dirPath = apiTemplateUploadPath + "/content/" + emsTemplate.getUserId();
		File fileDir = new File(dirPath);
		if(!fileDir.exists()) {
			fileDir.mkdir();
		} 
		
		FileOutputStream fos = null;
		OutputStreamWriter writer = null;
		try {
			File contentFile = new File(filePath);
			fos = new FileOutputStream(contentFile);
			writer = new OutputStreamWriter(fos, "UTF-8");
			writer.write(emsTemplate.getContFile()); 
			writer.flush();
		} catch(Exception e) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.TRAN_EXCEPTION + Const.API_ERROR_DELIMITER + "서식 등록에 오류가 발생했습니다 시스템관리자에게 문의해주세요");
		} finally {
			if(writer != null) try { writer.close(); } catch(Exception e) {}
			if(fos != null) try { fos.close(); } catch(Exception e) {}
		}
		
		//7.기본값 세팅 (서식등록할때 등룍해야하는정보.xlsx에서 TASK_DAO 기준 각 항목 설정 
		
		//8.설정한 정보로 DB 작업 
		if( inDao.InsertEmsSegment(emsSegment) < 1 ) {
			return -1;
		} 
		return inDao.insertEmsTemplate(emsTemplate);
	}



	
	
}
