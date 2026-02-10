package com.uracle.emsapbc.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.base.service.BaseService;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.dao.InBoundDao;
import com.uracle.emsapbc.model.RealSendMail;
import com.uracle.emsapbc.model.SendHistory01;
import com.uracle.emsapbc.model.SendHistory03;
import com.uracle.emsapbc.model.SrchSendHistory;

import kr.co.sict.crypto.EncryptAccUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class InBoundService extends BaseService {

	@Autowired 
	private InBoundDao inDao;
	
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
	
	
	public int registMail(RealSendMail mail, boolean hasBizkey) throws Exception {
		
		if(!hasBizkey) {
			mail.setBizkey(ApiUtils.getMd5(UUID.randomUUID().toString()));
		}
		
		mail.setName(EncryptAccUtil.encrypt(mail.getName()));
		mail.setEmail(EncryptAccUtil.encrypt(mail.getEmail()));
		
		return  inDao.insertRealSegmentData(mail);
	}
	
	
	public int registMailEncryptEmail(RealSendMail mail, boolean hasBizkey) throws Exception {
		
		if(!hasBizkey) {
			mail.setBizkey(ApiUtils.getMd5(UUID.randomUUID().toString()));
		}
		
		return  inDao.insertRealSegmentData(mail);
	}
}
