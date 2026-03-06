package com.uracle.emsapbc.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.uracle.emsapbc.base.dao.BaseDao;
import com.uracle.emsapbc.model.ApiKeyMngt;
import com.uracle.emsapbc.model.ApiLog;
import com.uracle.emsapbc.model.ApiSrvrInfo;
import com.uracle.emsapbc.model.ApiTokenMngt;
import com.uracle.emsapbc.model.DailyReport;
import com.uracle.emsapbc.model.EmsTemplateDetail;
import com.uracle.emsapbc.model.EmsTemplateList; 
import com.uracle.emsapbc.model.OggData;
import com.uracle.emsapbc.model.ReceiveYn;
import com.uracle.emsapbc.model.ResendMngt;



/**
 * 공통 Dao
 */
@Repository
public class CommonDao extends BaseDao {

	public ApiSrvrInfo selectApiSrvrInfo() {
        return (ApiSrvrInfo) selectOne("Sql.selectApiSrvrInfo");
    }

    
    public int insertApiSrvrInfo(ApiSrvrInfo apiSrvrInfo) throws SQLException {
    	return insert("Sql.insertApiSrvrInfo", apiSrvrInfo);
    }

    public int updateApiSrvrInfo(ApiSrvrInfo apiSrvrInfo) throws SQLException {
    	return update("Sql.updateApiSrvrInfo", apiSrvrInfo);
    }

	public ApiKeyMngt selectApiKeyMngtInfo(ApiKeyMngt keyMngt) {
        return (ApiKeyMngt) selectOne("Sql.selectApiKeyMngtInfo", keyMngt);
    }
	
	public ApiTokenMngt selectApiTokenMngtInfo(ApiKeyMngt keyMngt) {
        return (ApiTokenMngt) selectOne("Sql.selectApiTokenMngtInfo", keyMngt);
    }
	
    public int insertApiTokenMngtInfo(ApiTokenMngt apiTokenMngt) throws SQLException {
    	return insert("Sql.insertApiTokenMngtInfo", apiTokenMngt);
    }
    
	public ApiTokenMngt selectApiTokenMngtInfoByToken(ApiTokenMngt tokenMngt) {
        return (ApiTokenMngt) selectOne("Sql.selectApiTokenMngtInfoByToken", tokenMngt);
    }

    public int updateApiTokenMngtInfo(ApiTokenMngt apiTokenMngt) throws SQLException {
    	return insert("Sql.updateApiTokenMngtInfo", apiTokenMngt);
    }


	public List<EmsTemplateList> selectEmsTemplateList(EmsTemplateList.Search emsTemplateList) {
		return (List<EmsTemplateList>) selectList("Sql.selectEmsTemplateList", emsTemplateList);
	}
	
	public EmsTemplateDetail selectEmsTemplateDetail(EmsTemplateDetail.Search emsTemplate) {
        return (EmsTemplateDetail) selectOne("Sql.selectEmsTemplateDetail", emsTemplate);
    }
	
	public List<ResendMngt> selectResendMngtList(String yn) {
		return (List<ResendMngt>) selectList("Sql.selectResendMngtList", yn);
	}
	
    public int insertCpEdmNewList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEdmNewList", param);
    }
    
    public int insertCpEmsTbAutoLodList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbAutoLodList", param);
    }
    
    public int insertCpEmsTbBigData(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbBigData", param);
    }    
    
    public int insertCpEmsTbDeepLink(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbDeepLink", param);
    }
    
    public int insertCpEmsTbErmsList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbErmsList", param);
    }    
    
    public int insertCpEmsTbFdsList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbFdsList", param);
    }    
    
    public int insertCpEmsTbHmPw(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbHmPw", param);
    }
    
    public int insertCpEmsTbLmisCnfmList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbLmisCnfmList", param);
    }
    
    public int insertCpEmsTbLmms(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbLmms", param);
    }
    
    public int insertCpEmsTbLpoint(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbLpoint", param);
    }
    
    public int insertCpEmsTbOners(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbOners", param);
    }

    public int insertCpEmsTbOpList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbOpList", param);
    }
    
    public int insertCpEmsTbOwAdjIz(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbOwAdjIz", param);
    }
    
    public int insertCpEmsTbRschPlatDmcyList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbRschPlatDmcyList", param);
    }
    
    public int insertCpEmsTbRschPlatList(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbRschPlatList", param);
    }
    
    public int insertCpRealSegmentData(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpRealSegmentData", param);
    }   

    public int insertCpNeoSegmentData(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpNeoSegmentData", param);
    }  
    
    public int insertCpEmsTbOwAdjUnitAdjIz(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbOwAdjUnitAdjIz", param);
    } 
    
    public int insertCpEmsTbOwCopMcAdjIz(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbOwCopMcAdjIz", param);
    } 
    
    public int insertCpEmsTbOwVancoAdjIz(Map<String, Object> param) throws SQLException {
    	return insert("Sql.insertCpEmsTbOwVancoAdjIz", param);
    }     
    
	public List<OggData> selectOggData() {
        return (List<OggData>) selectList("Sql.selectOggData");
    }
	
    public int updateResendMngt(ResendMngt rm) throws SQLException {
    	return update("Sql.updateResendMngt", rm);
    }
    
    public int checkPatition(Map<String, Object> param) throws SQLException {
    	return (int) selectOne("Sql.checkPatition", param);
    }
    
    public int truncateTble(Map<String, Object> param) throws SQLException {
    	return delete("Sql.truncateTble", param);
    }
    
    public int dlt_NEO_RESPLOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_RESPLOG", param);
    }
    
    public int dlt_NEO_LINKLOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_LINKLOG", param);
    }
    
    public int dlt_NEO_LINK(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_LINK", param);
    }
    
    public int dlt_NEO_LINK_HIST(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_LINK_HIST", param);
    }
    
    public int dlt_NEO_ACTION_LOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_ACTION_LOG", param);
    }
    
    public int dlt_NEO_AR_DOMAINLOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_AR_DOMAINLOG", param);
    }
    
    public int dlt_NEO_AR_LINKLOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_AR_LINKLOG", param);
    }
    
    public int dlt_NEO_AR_RESPLOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_AR_RESPLOG", param);
    }
    
    public int dlt_NEO_ATTACH_FILE(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_ATTACH_FILE", param);
    }
    
    public int dlt_NEO_SEGMENT_FILE(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_SEGMENT_FILE", param);
    }
    
    public int dlt_NEO_USER_HIS(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_NEO_USER_HIS", param);
    }
    
    public int dlt_REAL_RESPLOG(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_REAL_RESPLOG", param);
    }
    
    public int dlt_EMS_TB_BIG_DATA(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_BIG_DATA", param);
    }
    
    public int dlt_EMS_TB_DEEPLINK(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_DEEPLINK", param);
    }
    
    public int dlt_EMS_TB_FDS(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_FDS", param);
    }
    
    public int dlt_EMS_TB_HM_PW(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_HM_PW", param);
    }
    
    public int dlt_EMS_TB_LMIS_CNFM_LIST(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_LMIS_CNFM_LIST", param);
    }
    
    public int dlt_EMS_TB_LMMS(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_LMMS", param);
    }
    
    public int dlt_EMS_TB_LPOINT(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_LPOINT", param);
    }    
    
    public int dlt_EMS_TB_ONERS(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_ONERS", param);
    }
    
    public int dlt_EMS_TB_OP_LIST(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_OP_LIST", param);
    }
    
    public int dlt_EMS_TB_OP_LIST_REAL(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_OP_LIST_REAL", param);
    }
    
    public int dlt_EMS_TB_OW_ADJ_IZ(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_OW_ADJ_IZ", param);
    } 
    
    public int dlt_EMS_TB_OW_ADJ_UNIT_ADJ_IZ(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_OW_ADJ_UNIT_ADJ_IZ", param);
    }
    
    public int dlt_EMS_TB_OW_COP_MC_ADJ_IZ(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_OW_COP_MC_ADJ_IZ", param);
    }
    
    public int dlt_EMS_TB_OW_VANCO_ADJ_IZ(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_OW_VANCO_ADJ_IZ", param);
    }
    
    public int dlt_EMS_TB_RSCH_PLAT_DMCY_LIST(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_RSCH_PLAT_DMCY_LIST", param);
    }    
    
    public int dlt_EMS_TB_RSCH_PLAT_LIST(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EMS_TB_RSCH_PLAT_LIST", param);
    }
    
    public int dlt_EDM_NEW_LIST(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EDM_NEW_LIST", param);
    }
    
    public int dlt_EDM_NEW_LIST_REAL(Map<String, Object> param) throws SQLException {
    	return delete("Sql.dlt_EDM_NEW_LIST_REAL", param);
    }
    
	public List<DailyReport> selectDailyReport() {
        return (List<DailyReport>) selectList("Sql.selectDailyReport");
    }
	
    public int updateUnscribe(ReceiveYn rn) throws SQLException {
    	return update("Sql.updateUnscribe", rn);
    }
	
    public int insertUnscribe(ReceiveYn rn) throws SQLException {
    	return insert("Sql.insertUnscribe", rn);
    }
    
    public int checkEDM_NEW_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEDM_NEW_LIST");
    }
    
    public int check2EDM_NEW_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EDM_NEW_LIST");
    }
    
    public int checkEMS_TB_AUTO_LOD_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_AUTO_LOD_LIST");
    }
    
    public int check2EMS_TB_AUTO_LOD_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_AUTO_LOD_LIST");
    }
    
    public int checkEMS_TB_BIG_DATA() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_BIG_DATA");
    }
    
    public int check2EMS_TB_BIG_DATA() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_BIG_DATA");
    }
    
    public int checkEMS_TB_DEEPLINK() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_DEEPLINK");
    }
    
    public int check2EMS_TB_DEEPLINK() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_DEEPLINK");
    }
    
    public int checkEMS_TB_ERMS_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_ERMS_LIST");
    }
    
    public int check2EMS_TB_ERMS_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_ERMS_LIST");
    }
    
    public int checkEMS_TB_FDS() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_FDS");
    }
    
    public int check2EMS_TB_FDS() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_FDS");
    }
    
    public int checkEMS_TB_HM_PW() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_HM_PW");
    }
    
    public int check2EMS_TB_HM_PW() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_HM_PW");
    }
    
    public int checkEMS_TB_LMIS_CNFM_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_LMIS_CNFM_LIST");
    }
    
    public int check2EMS_TB_LMIS_CNFM_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_LMIS_CNFM_LIST");
    }
    
    public int checkEMS_TB_LMMS() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_LMMS");
    }
    
    public int check2EMS_TB_LMMS() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_LMMS");
    }
    
    public int checkEMS_TB_LPOINT() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_LPOINT");
    }
    
    public int check2EMS_TB_LPOINT() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_LPOINT");
    }
    
    public int checkEMS_TB_ONERS() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_ONERS");
    }
    
    public int check2EMS_TB_ONERS() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_ONERS");
    }
    
    public int checkEMS_TB_OP_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_OP_LIST");
    }
    
    public int check2EMS_TB_OP_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_OP_LIST");
    }
    
    public int checkEMS_TB_OW_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_OW_ADJ_IZ");
    }
    
    public int check2EMS_TB_OW_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_OW_ADJ_IZ");
    }
    
    public int checkEMS_TB_RSCH_PLAT_DMCY_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_RSCH_PLAT_DMCY_LIST");
    }
    
    public int check2EMS_TB_RSCH_PLAT_DMCY_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_RSCH_PLAT_DMCY_LIST");
    }
    
    public int checkEMS_TB_RSCH_PLAT_LIST() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_RSCH_PLAT_LIST");
    }
    
    public int check2EMS_TB_RSCH_PLAT_LIST() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_RSCH_PLAT_LIST");
    }
    
    public int checkREAL_SEGMENT_DATA() throws SQLException {
    	return (int) selectOne("Sql.checkREAL_SEGMENT_DATA");
    }
    
    public int check2REAL_SEGMENT_DATA() throws SQLException {
    	return (int) selectOne("Sql.check2REAL_SEGMENT_DATA");
    }
    
    public int checkEMS_TB_OW_ADJ_UNIT_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_OW_ADJ_UNIT_ADJ_IZ");
    }
    
    public int check2EMS_TB_OW_ADJ_UNIT_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_OW_ADJ_UNIT_ADJ_IZ");
    }
    
    public int checkEMS_TB_OW_COP_MC_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_OW_COP_MC_ADJ_IZ");
    }
    
    public int check2EMS_TB_OW_COP_MC_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_OW_COP_MC_ADJ_IZ");
    }
    
    public int checkEMS_TB_OW_VANCO_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.checkEMS_TB_OW_VANCO_ADJ_IZ");
    }
    
    public int check2EMS_TB_OW_VANCO_ADJ_IZ() throws SQLException {
    	return (int) selectOne("Sql.check2EMS_TB_OW_VANCO_ADJ_IZ");
    }

    public int insertApiLog(ApiLog apiLog) throws SQLException {
    	return insert("Sql.insertApiLog", apiLog);
    }
}
