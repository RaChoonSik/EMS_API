package com.uracle.emsapbc.dao;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.uracle.emsapbc.base.dao.BaseDao;
import com.uracle.emsapbc.model.RealSendMail;
import com.uracle.emsapbc.model.SendHistory01;
import com.uracle.emsapbc.model.SendHistory03;
import com.uracle.emsapbc.model.SrchSendHistory;
import com.uracle.emsapbc.model.EmsTemplate;
import com.uracle.emsapbc.model.EmsSegment;



/**
 * 공통 Dao
 */
@Repository
public class InBoundDao extends BaseDao {

    public List<SendHistory01> getSendHistory01(SrchSendHistory  srch) throws SQLException {
    	
    	return (List<SendHistory01>) selectList("Sql.getSendHistory01", srch);
    }
    
    public List<SendHistory03> getSendHistory03(SrchSendHistory  srch) throws SQLException {
    	
    	return (List<SendHistory03>) selectList("Sql.getSendHistory03", srch);
    }    
 
    public int chkRealSegmentData(RealSendMail mail) throws SQLException {
    	
    	return (int) selectOne("Sql.chkRealSegmentData", mail);
    }   
    
    public int insertRealSegmentData(RealSendMail mail) throws SQLException {
    	return insert("Sql.insertRealSegmentData", mail);
    }
    
    public int InsertEmsSegment(EmsSegment emsSegment) throws SQLException {
    	return  insert("Sql.insertEmsSegmet", emsSegment);
    } 
    
    public int insertEmsTemplate(EmsTemplate emsTemplate) throws SQLException {
    	int result = 0;
    	//1.NEO_SEGMENT 
    	if ( insert("Sql.insertEms", emsTemplate) < 0 ) {
    		return -1; 
    	}

    	if ( insert("Sql.insertEmsTaskAlias", emsTemplate) < 0 ) {
    		return -1; 
    	}
    	
    	if ( insert("Sql.insertEmsTask", emsTemplate) < 0 ) {
    		return -1; 
    	}
    	
    	if ( insert("Sql.insertEmsTaskFile", emsTemplate) < 0 ) {
    		return -1; 
    	} 
    	return 1;
    	
    } 
}
