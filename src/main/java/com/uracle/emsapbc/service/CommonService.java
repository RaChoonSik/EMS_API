package com.uracle.emsapbc.service;

import java.io.File;
import java.io.FileWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.uracle.emsapbc.base.dto.DataMap;
import com.uracle.emsapbc.base.exception.ApiException;
import com.uracle.emsapbc.base.service.BaseService;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.common.SFTPUtil;
import com.uracle.emsapbc.dao.CommonDao;
import com.uracle.emsapbc.model.ApiKeyMngt;
import com.uracle.emsapbc.model.ApiLog;
import com.uracle.emsapbc.model.ApiSrvrInfo;
import com.uracle.emsapbc.model.ApiTokenMngt;
import com.uracle.emsapbc.model.DailyReport;
import com.uracle.emsapbc.model.EmsTemplateDetail;
import com.uracle.emsapbc.model.EmsTemplateList;
import com.uracle.emsapbc.model.ListReceiveYn;
import com.uracle.emsapbc.model.OggData;
import com.uracle.emsapbc.model.RealSendMail;
import com.uracle.emsapbc.model.ReceiveYn;
import com.uracle.emsapbc.model.ResendMngt;

import kr.co.sict.crypto.EncryptAccUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CommonService extends BaseService {

	@Autowired 
	private CommonDao commonDao;

	@Autowired 
	private InBoundService inService;
	
	/**
	 * 서버아이디
	 */
    @Value("${api.server.id}")
    protected String serverId;
	
   
	/**
	 * 서버감시 간격 단위 minute
	 */
    @Value("${task.watchSrvrInfo.interval}")
    protected String watchInterval;
	
	  
	/**
	 * 리스트성 API최대 출력건수
	 */
	@Value("${api.list.max}")
	protected String limitCnt;

	/**
	 * ogg연계용 로컬파일 패스
	 */
	@Value("${ogg.ftp.local.location}")
	protected String fileLocation;
	
	/**
	 * ogg연계용 리모트파일 패스
	 */
	@Value("${ogg.ftp.remote.location}")
	protected String remoteFileLocation;
	
	/**
	 * ogg연계용 파일 명
	 */
	@Value("${ogg.ftp.fileNm}")
	protected String fileNm;
	
	/**
	 * ogg연계용 FTP IP
	 */
	@Value("${ogg.ftp.ip}")
	protected String oggFtpIp;
	
	/**
	 * ogg연계용 FTP PORT
	 */
	@Value("${ogg.ftp.port}")
	protected String oggFtpPort;
	
	/**
	 * ogg연계용 FTP Id
	 */
	@Value("${ogg.ftp.id}")
	protected String oggFtpId;
	
	/**
	 * ogg연계용 FTP Pwd
	 */
	@Value("${ogg.ftp.pwd}")
	protected String oggFtpPwd;
	
	/**
	 * 파기partition table 파기주기 (단위 일)
	 */
	@Value("${remove.part.period}")
	protected String removePartPeriod;
	
	/**
	 * 파기partition table
	 */
	@Value("${remove.part.table}")
	protected String removePartTable;
	
	/**
	 * 파기 table 파기주기 (단위 일)
	 */
	@Value("${remove.table.period}")
	protected int removeTblPeriod;
	
	/**
	 * 발송결과 일일보고용 template no
	 */
	@Value("${dailyReportTaskNo}")
	protected String dailyReportTaskNo;
	
	
	/**
	 * 발송지연시 연계 SMS디렉토리
	 */
	@Value("${no.send.dir}")
	protected String noSendDir;
	
	/**
	 * 발송지연시 연계 파일 포멧
	 */
	@Value("${no.send.nm}")
	protected String noSendFileNm;
	
	
	/**
	 * 토큰 기한 무제한
	 */
	@Value("${token.expired.unlimited}")
	protected String tokenExpiredUnlimited;
	
	
	
	public boolean isMain() throws Exception {
		
		ApiSrvrInfo srvrInfo = commonDao.selectApiSrvrInfo();
		
		ApiSrvrInfo newSrvrInfo = new ApiSrvrInfo();
		
		newSrvrInfo.setFixed(Const.SRVRINFO_KRY);
		newSrvrInfo.setSrvrId(serverId);
		newSrvrInfo.setSrvrIp(ApiUtils.getServerIp());
		newSrvrInfo.setChkTm(ApiUtils.getLongTimeP17String());
	
		
		int rst = 0;
		if (srvrInfo == null) {

			rst = commonDao.insertApiSrvrInfo(newSrvrInfo);
			
			if (rst == 1) {
				
				rst = commonDao.updateApiSrvrInfo(newSrvrInfo);
				if (rst == 1) {
					return Boolean.TRUE;	
				} 
			}
			
		} else {
			
			if (srvrInfo.getSrvrId().equals(serverId)) {
				
				rst = commonDao.updateApiSrvrInfo(newSrvrInfo);
				if (rst == 1) {
					return Boolean.TRUE;	
				}
			}
			
			//  현재시간
			String thisTime = ApiUtils.getLongTimeP17String();
			// 서버시간 + Interval시간
			String chkTime = ApiUtils.addMinuteForTimeP17String(srvrInfo.getChkTm(), Integer.parseInt(watchInterval));
			
			// 서버시간 + Interval시간 > 현재시간 : 아직 대기모드여야함.
			if (ApiUtils.compareTextTime(chkTime, thisTime)) {
				
				return Boolean.FALSE;

			// 서버시간 + Interval시간 < 현재시간 : 아직 failOver해야함.
			} else {
				
				rst = commonDao.updateApiSrvrInfo(newSrvrInfo);
				if (rst == 1) {
					return Boolean.TRUE;	
				}
			}
		}
		
		
		return Boolean.FALSE;
	}
	
	
	
	public Map<String, Object> getAuthToken(ApiKeyMngt keyMngtval) throws Exception {
		
		DataMap<Object, Object> data = new DataMap<>();
		ApiKeyMngt keyMngt = commonDao.selectApiKeyMngtInfo(keyMngtval);
		

		if (keyMngt == null) {
			throw new ApiException(Const.TOKEN_ERROR.NO_DATA + Const.API_ERROR_DELIMITER + Const.NO_DATA);
		}
		
		//  현재시간
		String thisTime = ApiUtils.getLongTimeP17String();
		if (!ApiUtils.compareTextTime(keyMngt.getKeyExpiredDate(), thisTime)) {
			
			throw new ApiException(Const.TOKEN_ERROR.EXPIRED_TRANSKEY + Const.API_ERROR_DELIMITER + "Key 유효일이 지났습니다. 키 유효일 : " + keyMngt.getKeyExpiredDate());
		}			
			
		ApiTokenMngt tokenMngt = commonDao.selectApiTokenMngtInfo(keyMngt);

		String token = "";
		String expiredDate = "";
		if (tokenMngt != null) {
			
			token = tokenMngt.getToken();
			expiredDate = tokenMngt.getTokenExpiredDate();
		} else {
		
			
			String rawToken = UUID.randomUUID().toString();
			token = ApiUtils.getMd5(rawToken);

			if (tokenExpiredUnlimited.equalsIgnoreCase(Const.YN.YES)) {
				
				expiredDate = "99991231";
			} else {
				
				int expirePeriod = Integer.parseInt(keyMngt.getTokenExpiredPeriod());	
				expiredDate = ApiUtils.addMonthForSystemTimeP17String(expirePeriod).substring(0, 8);	
			}

			tokenMngt = new ApiTokenMngt();
			
			tokenMngt.setToken(token);
			tokenMngt.setUseYn(Const.YN.YES);
			tokenMngt.setRegDate(ApiUtils.getLongTimeP17String());
			tokenMngt.setTokenExpiredDate(expiredDate);
			tokenMngt.setTransKey(keyMngt.getTransKey());
			
			commonDao.insertApiTokenMngtInfo(tokenMngt);
		}
		
		data.put(Const.TOKEN, token);
		data.put("expiredDate", expiredDate);
		
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("data", data);
		
		// Response
		return result;
	 }	

	
	public boolean isValidToken(String authToken) throws Exception {
		
		ApiTokenMngt tokenMngt = new ApiTokenMngt();
		tokenMngt.setToken(authToken);
		
		ApiTokenMngt aTokenMngt = commonDao.selectApiTokenMngtInfoByToken(tokenMngt);
		if (aTokenMngt == null) {
			
			throw new ApiException(Const.TOKEN_ERROR.INVALID_TOKEN_INHEADER + Const.API_ERROR_DELIMITER + "헤더의 TOKEN정보가 유효 하지 않습니다.");
		}
		
		String tokenExpiredDate = aTokenMngt.getTokenExpiredDate();
		
		if (!ApiUtils.isNull(tokenExpiredDate) && tokenExpiredDate.length() ==8) {
			tokenExpiredDate = tokenExpiredDate + "235959000";
		}
		
		//  현재시간
		String thisTime = ApiUtils.getLongTimeP17String();
		
		// 현재시간이 토큰만료일을 오보하였다면 에러
		if (!ApiUtils.compareTextTime(tokenExpiredDate, thisTime)) {
			
			throw new ApiException(Const.TOKEN_ERROR.EXPIRED_TOKEN + Const.API_ERROR_DELIMITER + "TOKEN 유효일이 지났습니다. 토큰 유효일 : " + tokenExpiredDate);
		}
		
		return Boolean.TRUE;
	}
	
	
	public boolean deleteAuthToken(ApiTokenMngt tokenMngt) throws Exception {
		
		ApiTokenMngt aTokenMngt = commonDao.selectApiTokenMngtInfoByToken(tokenMngt);

		if (aTokenMngt == null) {
			throw new ApiException(Const.TOKEN_ERROR.INVALID_TOKEN + Const.API_ERROR_DELIMITER + "TOKEN정보가 유효 하지 않습니다.");
		}
		aTokenMngt.setUseYn(Const.YN.NO);
		
		int rst = commonDao.updateApiTokenMngtInfo(aTokenMngt);
		if (rst == 0) {
			
			return Boolean.FALSE;
		}
		
		return Boolean.TRUE;
	}


	public Map<String, Object> getEmsTemplateList(EmsTemplateList.Search emsTemplateList) throws Exception {
		//매개변수 없으면 전체 조회로 수정되어(06/04) 주석처리
		
		/*
		if(emsTemplateList.isNullable()) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.NO_VALID_PARAMETER + Const.API_ERROR_DELIMITER + "유효한 매개변수가 들어있지 않습니다.");
		}
		*/
		emsTemplateList.setLimitCnt(limitCnt);
		if((emsTemplateList.getStartCnt() != null && !emsTemplateList.getStartCnt().chars().allMatch(Character::isDigit))) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.INVALID_PARAMETER_STARTCNT + Const.API_ERROR_DELIMITER + "시작 번호 값이 유효하지 않습니다.");
		}
		DataMap<Object, Object> data = new DataMap<>();
		List<EmsTemplateList> emsList = commonDao.selectEmsTemplateList(emsTemplateList);
		if(emsList.isEmpty() || emsList == null) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.NO_DATA + Const.API_ERROR_DELIMITER + "해당되는 데이터가 없습니다.");
		}
		data.put("list", emsList);
		
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("data", data);
		
		return result;
	}


	public Map<String, Object> getEmsTemplateDetail(EmsTemplateDetail.Search emsTemplate) throws Exception {
		if(emsTemplate.getTaskNo() == null) {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.NO_VALID_PARAMETER + Const.API_ERROR_DELIMITER + "유효한 매개변수가 들어있지 않습니다.");
		}
		EmsTemplateDetail emsDetail = commonDao.selectEmsTemplateDetail(emsTemplate);
		
		Map<String, Object> result = new HashMap<String, Object>();
		if( emsDetail != null){
			result.put("data", emsDetail.getContFile());
		}else {
			throw new ApiException(Const.EMS_TEMPLATE_ERROR.NO_DATA + Const.API_ERROR_DELIMITER + "해당되는 데이터가 없습니다.");
		}
		
		return result;
	}
	

	/**
	 * -- 1. EDM_NEW_LIST (PK: INPUT_DATA|CNO|WORKDAY)
	 * EDM_NEW_LIST|INPUT_DATA|CNO|WORKDAY
	 * 
	 * -- 2. EMS_TB_AUTO_LOD_LIST(PK: WORKDAY|SEQ|MAIL_TYPE|MEM_CNO)
	 * EMS_TB_AUTO_LOD_LIST|WORKDAY|SEQ|MAIL_TYPE|MEM_CNO
	 * 
	 * -- 3.EMS_TB_BIG_DATA(PK: WORKDAY|SEQ) EMS_TB_BIG_DATA|WORKDAY|SEQ
	 * 
	 * -- 4.EMS_TB_DEEPLINK(PK: WORKDAY|SEQ) EMS_TB_DEEPLINK|WORKDAY|SEQ
	 * 
	 * -- 5.EMS_TB_ERMS_LIST(PK: WORKDAY|SEQ|CNO) EMS_TB_ERMS_LIST|WORKDAY|SEQ|CNO
	 * 
	 * -- 6.EMS_TB_FDS(PK: WORKDAY|SEQ) EMS_TB_FDS|WORKDAY|SEQ
	 * 
	 * -- 7.EMS_TB_HM_PW(PK: WORKDAY|SEQ) EMS_TB_HM_PW|WORKDAY|SEQ
	 * 
	 * -- 8.EMS_TB_LMIS_CNFM_LIST(PK: INPUT_DATA|DATA_GUBUN|WORKDAY|SEQ)
	 * EMS_TB_LMIS_CNFM_LIST|INPUT_DATA|DATA_GUBUN|WORKDAY|SEQ
	 * 
	 * -- 9.EMS_TB_LMMS(PK: WORKDAY|SEQ) EMS_TB_LMMS|WORKDAY|SEQ
	 * 
	 * -- 10.EMS_TB_LPOINT(PK: WORKDAY|SEQ) EMS_TB_LPOINT|WORKDAY|SEQ
	 * 
	 * -- 11.EMS_TB_ONERS(PK: WORKDAY|SEQ) EMS_TB_ONERS|WORKDAY|SEQ
	 * 
	 * -- 12.EMS_TB_OP_LIST(PK: INPUT_DATA|DATA_GUBUN|CNO)
	 * EMS_TB_OP_LIST|INPUT_DATA|DATA_GUBUN|CNO
	 * 
	 * -- 13.EMS_TB_OW_ADJ_IZ(PK: WORKDAY|SEQ) EMS_TB_OW_ADJ_IZ|WORKDAY|SEQ
	 * 
	 * -- 14.EMS_TB_RSCH_PLAT_DMCY_LIST(PK: INPUT_DATA|DATA_GUBUN|WORKDAY|SEQ|CNO)
	 * EMS_TB_RSCH_PLAT_DMCY_LIST|INPUT_DATA|DATA_GUBUN|WORKDAY|SEQ|CNO
	 * 
	 * -- 15.EMS_TB_RSCH_PLAT_LIST(PK: WORKDAY|SEQ|CNO)
	 * EMS_TB_RSCH_PLAT_LIST|WORKDAY|SEQ|CNO
	 * 
	 * -- 16.REAL_SEGMENT_DATA(PK: BIZKEY) REAL_SEGMENT_DATA|BIZKEY
	 * 
	 * 
	 * -- 본문 리스트 테이블 -- 17. EMS_TB_OW_ADJ_UNIT_ADJ_IZ(PK:
	 * WORKDAY|ADJ_UNIT_C|S_CRI_DT|E_CRI_DT)
	 * EMS_TB_OW_ADJ_UNIT_ADJ_IZ|WORKDAY|ADJ_UNIT_C|S_CRI_DT|E_CRI_DT
	 * 
	 * -- 18. EMS_TB_OW_COP_MC_ADJ_IZ(PK:
	 * WORKDAY|COP_UNIT_C|ADJ_UNIT_C|COP_MCNO|S_CRI_DT|E_CRI_DT)
	 * EMS_TB_OW_COP_MC_ADJ_IZ|WORKDAY|COP_UNIT_C|ADJ_UNIT_C|COP_MCNO|S_CRI_DT|
	 * E_CRI_DT
	 * 
	 * -- 19. EMS_TB_OW_VANCO_ADJ_IZ(PK: WORKDAY|APR_YM|VANCO_C)
	 * EMS_TB_OW_VANCO_ADJ_IZ|WORKDAY|APR_YM|VANCO_C
	 */
	public void resendWatcher() throws Exception {
		
		try {
			List<ResendMngt> list = commonDao.selectResendMngtList(Const.YN.NO);
			log.debug("resend cnt : " + list.size());
			
			for (ResendMngt mngt : list) {
				
				String seq = String.valueOf(Math.random()).substring(0, 17);
				String inputData = ("RESEND" + ApiUtils.getLongTimeP17String() + Math.random()).substring(0, 35);
				String workday = ApiUtils.getShortDateString();
				
				String[] arrBizKey = mngt.getBizKey().split(Const.RESEND_WATCHER_TBL.RESEND_DELIMITER);
				String trgtTbl = "";
				if (arrBizKey.length > 1) {
					trgtTbl = arrBizKey[0];	
				}
				Map<String, Object> map = new HashMap<String, Object>();
				
				switch(trgtTbl) {
					case Const.RESEND_WATCHER_TBL.EDM_NEW_LIST :
						// REAL
						map.put("inputData", 	arrBizKey[1]);
						map.put("cno", 			arrBizKey[2]);
						map.put("workDay", 		arrBizKey[3]);
						map.put("taskNo", 		mngt.getTaskNo());

						map.put("newInputData", 	inputData);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEdmNewList(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_AUTO_LOD_LIST :
						// REAL
						map.put("workDay", 		arrBizKey[1]);
						map.put("seq", 			arrBizKey[2]);
						map.put("mailType", 	arrBizKey[3]);
						map.put("memCno", 		arrBizKey[4]);
						map.put("taskNo", 		mngt.getTaskNo());
						
						commonDao.insertCpEmsTbAutoLodList(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_BIG_DATA :
						
						map.put("workDay", 		arrBizKey[1]);
						map.put("seq", 			arrBizKey[2]);
						map.put("taskNo", 		mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbBigData(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_DEEPLINK :
						
						map.put("workDay", 		arrBizKey[1]);
						map.put("seq", 			arrBizKey[2]);
						map.put("taskNo", 		mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbDeepLink(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_ERMS_LIST :
						
						map.put("workDay", 		arrBizKey[1]);
						map.put("seq", 			arrBizKey[2]);
						map.put("cno", 			arrBizKey[3]);
						map.put("taskNo", 		mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbErmsList(map);						
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_FDS :

						map.put("workDay", 		arrBizKey[1]);
						map.put("seq", 			arrBizKey[2]);
						map.put("taskNo", 		mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbFdsList(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_HM_PW :
						
						map.put("workDay", 		arrBizKey[1]);
						map.put("seq", 			arrBizKey[2]);
						map.put("taskNo", 		mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbHmPw(map);	
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_LMIS_CNFM_LIST :
						
						map.put("inputData", 		arrBizKey[1]);
						map.put("dataGubun", 		arrBizKey[2]);
						map.put("workDay", 			arrBizKey[3]);
						map.put("seq", 				arrBizKey[4]);
						map.put("taskNo", 		    mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbLmisCnfmList(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_LMMS :
						
						map.put("workDay", 			arrBizKey[1]);
						map.put("seq", 				arrBizKey[2]);
						map.put("taskNo", 		    mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbLmms(map);
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_LPOINT :
						
						map.put("workDay", 			arrBizKey[1]);
						map.put("seq", 				arrBizKey[2]);
						map.put("taskNo", 		    mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbLpoint(map);
						
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_ONERS :
						
						map.put("workDay", 			arrBizKey[1]);
						map.put("seq", 				arrBizKey[2]);
						map.put("taskNo", 		    mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbOners(map);
						
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_OP_LIST :
						//real
						map.put("inputData", 		arrBizKey[1]);
						map.put("dataGubun", 		arrBizKey[2]);
						map.put("cno", 				arrBizKey[3]);
						map.put("taskNo", 		    mngt.getTaskNo());

						
						commonDao.insertCpEmsTbOpList(map);
						
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_OW_ADJ_IZ :
						
						map.put("workDay", 			arrBizKey[1]);
						map.put("seq", 				arrBizKey[2]);
						map.put("taskNo", 		    mngt.getTaskNo());

						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbOwAdjIz(map);
						
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_RSCH_PLAT_DMCY_LIST :
						
						map.put("inputData", 		arrBizKey[1]);
						map.put("dataGubun", 		arrBizKey[2]);
						map.put("workday", 			arrBizKey[3]);
						map.put("seq", 				arrBizKey[4]);
						map.put("cno", 				arrBizKey[5]);
						map.put("taskNo", 		    mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbRschPlatDmcyList(map);
						
						break;
					case Const.RESEND_WATCHER_TBL.EMS_TB_RSCH_PLAT_LIST :
						
						map.put("workday", 			arrBizKey[1]);
						map.put("seq", 				arrBizKey[2]);
						map.put("cno", 				arrBizKey[3]);
						map.put("taskNo", 		    mngt.getTaskNo());
						
						map.put("newSeq", 	seq);
						map.put("newWorkDay", 		workday);
						
						commonDao.insertCpEmsTbRschPlatList(map);
						
						break;
//					case Const.RESEND_WATCHER_TBL.REAL_SEGMENT_DATA :
//						
//						map.put("bizkey", 				arrBizKey[1]);
//						map.put("newKey", 		    ApiUtils.getMd5(UUID.randomUUID().toString()));
//						map.put("taskNo", 		    mngt.getTaskNo());
//
//						commonDao.insertCpRealSegmentData(map);
//						
//						break;					
//					case Const.RESEND_WATCHER_TBL.EMS_TB_OW_ADJ_UNIT_ADJ_IZ :
//						
//						map.put("workday", 				arrBizKey[1]);
//						map.put("adjUnitC", 		    arrBizKey[2]);
//						map.put("sCriDt", 		    	arrBizKey[3]);
//						map.put("eCriDt",	 		    arrBizKey[4]);
//						map.put("taskNo", 		    mngt.getTaskNo());
//
//						
//						map.put("newWorkDay", 		arrBizKey[3]);
//						
//						commonDao.insertCpEmsTbOwAdjUnitAdjIz(map);
//						
//						break;					
//					case Const.RESEND_WATCHER_TBL.EMS_TB_OW_COP_MC_ADJ_IZ :
//						
//						map.put("workday", 				arrBizKey[1]);
//						map.put("copUnitC", 		    arrBizKey[2]);
//						map.put("adjUnitC", 	    	arrBizKey[3]);
//						map.put("copMcno",	 		    arrBizKey[4]);
//						map.put("sCriDt", 		    	arrBizKey[5]);
//						map.put("eCriDt",	 		    arrBizKey[6]);						
//						map.put("taskNo", 		    mngt.getTaskNo());
//
//						commonDao.insertCpEmsTbOwCopMcAdjIz(map);
//						
//						
//						break;					
//					case Const.RESEND_WATCHER_TBL.EMS_TB_OW_VANCO_ADJ_IZ :
//						
//						map.put("workday", 				arrBizKey[1]);
//						map.put("aprYm", 		   		arrBizKey[2]);
//						map.put("vancoC", 	    		arrBizKey[3]);
//						map.put("taskNo", 		    mngt.getTaskNo());
//
//						commonDao.insertCpEmsTbOwVancoAdjIz(map);						
//						
//						break;					
					default : // RealSegmentData는 예외
						map.put("bizkey", 			arrBizKey[0]);
						map.put("newKey", 		    ApiUtils.getMd5(UUID.randomUUID().toString()));
						map.put("taskNo", 		    mngt.getTaskNo());

						int cnt = commonDao.insertCpRealSegmentData(map);
						if (cnt == 0) {
							
//							double random = Math.random();
							
//							map.put("newKey", 		
//									(ApiUtils.getLongTimeP17String() + String.valueOf(random)).substring(0, 29));
							
							
							cnt = commonDao.insertCpNeoSegmentData(map);
							if (cnt == 0 ) {
								
								log.error("REAL_SEGMENT_DATA, NEO_SEGMENT_DATA를 재발송 중 해당되는 데이터를 찾지 못했습니다. bizkey : " + arrBizKey[0]);
							}
						}
						
						//log.error("T_RESEND_MNGT 테이블의 값이 이샇합니다. SEG_NO : " + mngt.getSegNo());
				}
				
				mngt.setSegNo(mngt.getSegNo());
				mngt.setResendYn(Const.YN.YES);
				mngt.setResendDt(ApiUtils.getLongTimeP17String());
				
				commonDao.updateResendMngt(mngt);
			}
		} catch (Exception e) {
			
			throw e;
		}
	}

	/**
	 * 0 : 전송할 결과 없슴
	 * 1 : 전송할 결과 있슴 
	 * -1 : Exception(예외상황)
	 * @return
	 * @throws Exception
	 */
	public int oggProcessor() throws Exception {

		List<OggData> oggData = commonDao.selectOggData();
		
		
		log.debug("ogg 연동 건수 : " + oggData.size());
		
		List<String> headerList = new ArrayList<>();
		headerList.add("BIZKEY");
		headerList.add("MEMBER_ID");
		headerList.add("SEND_TIME");
		headerList.add("DELIVER_TIME");
		headerList.add("CLICK_TIME");
		headerList.add("OPEN_TIME");
		headerList.add("ERROR_CODE");
		
		List<String[]> data = new ArrayList<String[]>();
		
		for(OggData od : oggData) {
			String[] tempString = new String[7]; 
			
			tempString[0] = od.getBizkey();
			tempString[1] = od.getMemberId();
			tempString[2] = od.getSendTime();
			tempString[3] = od.getDeliverTime();
			tempString[4] = od.getClickTime();
			tempString[5] = od.getOpentime();
			tempString[6] = od.getErrorCode();
			data.add(tempString);
		}
		String fileFullName= fileNm + ApiUtils.getShortDateStringYYMMDDHH24();
		log.debug("fileLocation + / + fileFullName : " + fileLocation + "/" + fileFullName);
		String filePath = ApiUtils.makeCsvFile(fileLocation + "/" + fileFullName, headerList, data);
		
		
		ApiUtils.makeFinFile(filePath);
		List<String> fileNms = new ArrayList<String>();
		fileNms.add(fileFullName+".csv");
		
		ApiUtils.makeZip(fileLocation, fileFullName , fileNms);
		SFTPUtil sftpUtil = new SFTPUtil();
		try {
			
			log.debug("SFTP CONNECT");
			sftpUtil.sftpInit(this.oggFtpIp, Integer.parseInt(this.oggFtpPort), this.oggFtpId, this.oggFtpPwd, "");
			log.debug("SFTP CONNECTED");
			sftpUtil.sftpFileUpload(remoteFileLocation, this.fileLocation, fileFullName+".zip");
			sftpUtil.sftpFileUpload(remoteFileLocation, this.fileLocation, fileFullName+".FIN");
			log.debug("SFTP FILEUPLOAD");

		} catch (Exception e) {
			throw e;
		
		} finally {
			
			sftpUtil.disconnect();
			log.debug("SFTP DICONNECTED");
		}
		
		
		return 1;
	}

	public void dataPartRemover() throws Exception {
		
		String[] partPeriod = removePartPeriod.split(",");
		String[] partTable = removePartTable.split(",");
		
		if (partPeriod.length != partTable.length) {

			throw new Exception("파티션 삭제 테이블과 보관 기간의 수가 다릅니다.[remove.part.period] " + partPeriod.length
					+ " [remove.part.table] " + partTable.length);
		}
		
		Map<String, Object> map = null;
		for (int i = 0; i < partTable.length; i++) {
			// table 삭제
			int deleteMinute = Integer.parseInt(partPeriod[i]) * 1440;
			String targetPartition = "P" + ApiUtils.addMinuteForSystemTimeP17String(-deleteMinute).substring(0, 6);

			map = new HashMap<String, Object>();
			
			map.put("tbl", 	partTable[i]);
			map.put("ptn", 	targetPartition);

			try {
				if (commonDao.checkPatition(map) == 1) {
					commonDao.truncateTble(map);	
				}
			} catch (SQLException e) {
				
				log.error("table truncate 에 실패하였습니다. 대상 테이블 : " + partTable[i] + " 대상 파티션: " + targetPartition);
			}
		}
	}
	
	public void dataTblRemover() throws Exception {
		
		Map<String, Object> map = null;
			// table 삭제
		int deleteMinute = removeTblPeriod * 1440;
		String date = ApiUtils.addMinuteForSystemTimeP17String(-deleteMinute).substring(0, 6);

		map = new HashMap<String, Object>();
		map.put("date", 	date);

		try {
			commonDao.dlt_NEO_RESPLOG(map);
		    
			commonDao.dlt_NEO_LINKLOG(map);
		    
			commonDao.dlt_NEO_LINK(map);
		    
			commonDao.dlt_NEO_LINK_HIST(map);
		    
			commonDao.dlt_NEO_ACTION_LOG(map);
		    
			commonDao.dlt_NEO_AR_DOMAINLOG(map);
		    
			commonDao.dlt_NEO_AR_LINKLOG(map);
		    
			commonDao.dlt_NEO_AR_RESPLOG(map);
		    
			commonDao.dlt_NEO_ATTACH_FILE(map);
		    
			commonDao.dlt_NEO_SEGMENT_FILE(map);
		    
			commonDao.dlt_NEO_USER_HIS(map);
		    
			commonDao.dlt_REAL_RESPLOG(map);
		    
			commonDao.dlt_EMS_TB_BIG_DATA(map);
		    
			commonDao.dlt_EMS_TB_DEEPLINK(map);
		    
			commonDao.dlt_EMS_TB_FDS(map);
		    
			commonDao.dlt_EMS_TB_HM_PW(map);
		    
			commonDao.dlt_EMS_TB_LMIS_CNFM_LIST(map);
		    
			commonDao.dlt_EMS_TB_LMMS(map);
		    
			commonDao.dlt_EMS_TB_LPOINT(map);
		    
			commonDao.dlt_EMS_TB_ONERS(map);
		    
			commonDao.dlt_EMS_TB_OP_LIST(map);
		    
			commonDao.dlt_EMS_TB_OP_LIST_REAL(map);
		    
			commonDao.dlt_EMS_TB_OW_ADJ_IZ(map);
		    
			commonDao.dlt_EMS_TB_OW_ADJ_UNIT_ADJ_IZ(map);
		    
			commonDao.dlt_EMS_TB_OW_COP_MC_ADJ_IZ(map);
		    
			commonDao.dlt_EMS_TB_OW_VANCO_ADJ_IZ(map);
		    
			commonDao.dlt_EMS_TB_RSCH_PLAT_DMCY_LIST(map);
		    
			commonDao.dlt_EMS_TB_RSCH_PLAT_LIST(map);
		    
			commonDao.dlt_EDM_NEW_LIST(map);
		    
			commonDao.dlt_EDM_NEW_LIST_REAL(map);

		} catch (SQLException e) {
			
			log.error("table 삭제에 실패하였습니다.");
		}

	}
	
	public void dailyReport() throws Exception {
		
		List<DailyReport> listDr = commonDao.selectDailyReport();
		
		for (DailyReport dr : listDr) {
			
			RealSendMail mail = new RealSendMail();
			mail.setCno(dr.getUserId());
			mail.setName(dr.getUserNm());
			mail.setEmail(dr.getUserEm());			
			mail.setParam0(dr.getMap0());
			mail.setParam1(dr.getMap1());
			mail.setParam2(dr.getMap2());
			mail.setParam3(dr.getMap3());
			mail.setParam4(dr.getMap4());
			mail.setMap1("");
			mail.setMap2("");
			mail.setMap3("");
			mail.setMap4("");
			mail.setMap5("");
			mail.setMap6("");
			mail.setMap7("");
			mail.setMap8("");
			mail.setMap9("");
			mail.setMap10("");
			mail.setMap11("");
			mail.setMap12("");
			mail.setMap13("");
			mail.setMap14("");
			mail.setMap15("");
			mail.setMap16("");
			mail.setMap17("");
			mail.setMap18("");
			mail.setMap19("");
			mail.setMap20("");
			mail.setMap21("");
			mail.setMap22("");
			mail.setMap23("");
			mail.setMap24("");
			mail.setMap25("");
			mail.setMap26("");
			mail.setMap27("");
			mail.setMap28("");
			mail.setMap29("");
			mail.setMap30("");
			mail.setAttachFile01("");
			mail.setAttachFile02("");
			mail.setAttachFile03("");
			mail.setAttachFile04("");
			mail.setAttachFile05("");
			mail.setTaskNo(dailyReportTaskNo);
			
			inService.registMailEncryptEmail(mail, false);
		}
	}
	
	public void receiveYn(ListReceiveYn listReceiveYn) throws Exception {
		
		for (ReceiveYn receiveyn : listReceiveYn.getListReceiveYn()) {
			
			if (commonDao.updateUnscribe(receiveyn) == 0) {
				
				commonDao.insertUnscribe(receiveyn);
			}
		}
	}
	
	
	public void delaySend() throws Exception {
		
		int checkCnt = 0;
		String troubleTbl = "";
		/*
		 * 30분전의 첫 레코드가 로그 테이블에 있는지 확인 
		 * 둘다 0이 던가 둘다 1이 어야 함 어긋 나면 엔진에서 
		 * 로그에 안 넣었다고 판단.
		 */
//		if (commonDao.checkEDM_NEW_LIST() != commonDao.check2EDM_NEW_LIST()) {
//			
//			checkCnt++;
//			troubleTbl = "EDM_NEW_LIST";
//		} 
//		if (commonDao.checkEMS_TB_AUTO_LOD_LIST() != commonDao.check2EMS_TB_AUTO_LOD_LIST()) {
//			
//			checkCnt++;
//			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_AUTO_LOD_LIST";
//		} 
		if (commonDao.checkEMS_TB_BIG_DATA() != commonDao.check2EMS_TB_BIG_DATA()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_BIG_DATA";
		} 
		
		if (commonDao.checkEMS_TB_DEEPLINK() != commonDao.check2EMS_TB_DEEPLINK()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_DEEPLINK";
		} 
		
		if (commonDao.checkEMS_TB_ERMS_LIST() != commonDao.check2EMS_TB_ERMS_LIST()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EDM_NEW_LIST";
		} 
		if (commonDao.checkEMS_TB_FDS() != commonDao.check2EMS_TB_FDS()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_FDS";
		} 
		if (commonDao.checkEMS_TB_HM_PW() != commonDao.check2EMS_TB_HM_PW()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EDM_NEW_LIST";
		} 
		if (commonDao.checkEMS_TB_LMIS_CNFM_LIST() != commonDao.check2EMS_TB_LMIS_CNFM_LIST()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_LMIS_CNFM_LIST";
		} 
		if (commonDao.checkEMS_TB_LPOINT() != commonDao.check2EMS_TB_LPOINT()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_LPOINT";
		} 
		if (commonDao.checkEMS_TB_ONERS() != commonDao.check2EMS_TB_ONERS()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_ONERS";
		} 
//		if (commonDao.checkEMS_TB_OP_LIST() != commonDao.check2EMS_TB_OP_LIST()) {
//			
//			checkCnt++;
//			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_OP_LIST";
//		} 
		if (commonDao.checkEMS_TB_OW_ADJ_IZ() != commonDao.check2EMS_TB_OW_ADJ_IZ()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_OW_ADJ_IZ";
		} 
		if (commonDao.checkEMS_TB_RSCH_PLAT_DMCY_LIST() != commonDao.check2EMS_TB_RSCH_PLAT_DMCY_LIST()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_RSCH_PLAT_DMCY_LIST";
		} 
		if (commonDao.checkEMS_TB_RSCH_PLAT_LIST() != commonDao.check2EMS_TB_RSCH_PLAT_LIST()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_RSCH_PLAT_LIST";
		} 
		if (commonDao.checkREAL_SEGMENT_DATA() != commonDao.check2REAL_SEGMENT_DATA()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "REAL_SEGMENT_DATA";
		} 
		if (commonDao.checkEMS_TB_OW_ADJ_UNIT_ADJ_IZ() != commonDao.check2EMS_TB_OW_ADJ_UNIT_ADJ_IZ()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_OW_ADJ_UNIT_ADJ_IZ";
		} 
		if (commonDao.checkEMS_TB_OW_COP_MC_ADJ_IZ() != commonDao.check2EMS_TB_OW_COP_MC_ADJ_IZ()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_OW_COP_MC_ADJ_IZ";
		} 
		if (commonDao.checkEMS_TB_OW_VANCO_ADJ_IZ() != commonDao.check2EMS_TB_OW_VANCO_ADJ_IZ()) {
			
			checkCnt++;
			troubleTbl = troubleTbl + Const.SPACE +  "EMS_TB_OW_VANCO_ADJ_IZ";
		}
		
		sendSms(troubleTbl, checkCnt);
	}
	
	public boolean recordApiLog(ApiLog apiLog) throws Exception {
		
		
		try {
			
			commonDao.insertApiLog(apiLog);
			return Boolean.TRUE;
		
		} catch (SQLException e) {
			throw e;
		}
		
	}
	
	
	
	
	private void sendSms(String troubleTbl, int checkCnt) throws Exception {
		
		String msg = "NORMAL 정상\n";
		if (checkCnt > 0) {
			
			msg = "FAIL 30분 동안 이메일 발송이 안된 건이 있으니 확인 바랍니다. [" + troubleTbl + "]\n";
		}
		
		String today = ApiUtils.getShortDateStringYY();

		//String fname = noSendDir + "\\" + noSendFileNm.replaceAll("YYMMDD", today);
		//File f = new File(noSendDir + "\\" + noSendFileNm.replaceAll("YYMMDD", today));

		String fname = noSendDir +  "email_alert." + today;
		File f = new File(noSendDir +  "email_alert." + today);
		log.debug("fname : " + fname);
		
		FileWriter fw = new FileWriter(fname, true);
		
		fw.write(msg);
		
		fw.close();
		
		f.setReadable(true,false);
		f.setWritable(true, true);
		f.setExecutable(false,false);
	}
	
	private boolean deleteDirectory(File targetDir) {
		
		if (!targetDir.exists()) {
			
			log.info(targetDir + " 경로가 존재 안함");
			return false;
		}
		
		File[] files = targetDir.listFiles();
		for (File file : files) {
			if (file.isDirectory()) {
				deleteDirectory(file);
			}
			file.delete();
		}
		return true;
	}
}