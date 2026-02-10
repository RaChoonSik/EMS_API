package com.uracle.emsapbc.base.dao;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.sql.DataSource;

import org.apache.commons.collections.map.CaseInsensitiveMap;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.support.SqlSessionDaoSupport;
import org.springframework.stereotype.Repository;

import lombok.extern.slf4j.Slf4j;

/**
 * 기본 DAO 클래스
 */
@Repository
@Slf4j
public class BaseDao extends SqlSessionDaoSupport {
	
    @Resource
    public void setSqlSessionFactory(SqlSessionFactory sqlSessionFactory){
      super.setSqlSessionFactory(sqlSessionFactory);
    }

    public DataSource getDataSource() {
        return getSqlSession().getConfiguration().getEnvironment().getDataSource();
    }

    public int insert(String id) {
        return getSqlSession().insert("mapper." + id);
    }

    public int insert(String id, Object obj) {
        return getSqlSession().insert("mapper." + id, obj);
    }

    public int insert(String id, Map<String, Object> paramMap) {
        return getSqlSession().insert("mapper." + id, paramMap);
    }

    public int update(String id) {
        return getSqlSession().update("mapper." + id);
    }

    public int update(String id, Object obj) {
        return getSqlSession().update("mapper." + id, obj);
    }

    public int update(String id, Map<String, Object> paramMap) {
        return getSqlSession().update("mapper." + id, paramMap);
    }

    public int delete(String id) {
        return getSqlSession().delete("mapper." + id);
    }

    public int delete(String id, Object obj) {
        return getSqlSession().delete("mapper." + id, obj);
    }

    public int delete(String id, Map<String, Object> paramMap) {
        return getSqlSession().delete("mapper." + id, paramMap);
    }

    public void select(String id, Object obj, ResultHandler<?> resultHandler) {
        getSqlSession().select("mapper." + id, obj, resultHandler);
    }

    public Object selectOne(String id) {
    	Object result = getSqlSession().selectOne("mapper." + id);
        return result;
    }

    public Object selectOne(String id, Object obj) {
    	Object result = getSqlSession().selectOne("mapper." + id, obj);
        return result;
    }

    public Object selectOne(String id, Map<String, Object> paramMap) {
    	Object result = getSqlSession().selectOne("mapper." + id, paramMap);
        return result;
    }

    public List<?> selectList(String id) {
    	List<?> result = getSqlSession().selectList("mapper." + id);
        return (List<?>) result;
    }

    public List<?> selectList(String id, Object obj) {
    	List<?> result = getSqlSession().selectList("mapper." + id, obj);
        return (List<?>) result;
    }

    public List<?> selectList(String id, Map<String, Object> paramMap) {
    	List<?> result = getSqlSession().selectList("mapper." + id, paramMap);
    	return (List<?>) result;
    }

    public <K, V> Map<K, V> selectMap(String id, String mapKey) {
        return getSqlSession().selectMap("mapper." + id, mapKey);
    }

    public <K, V> Map<K, V> selectMap(String id, Object obj, String mapKey) {
        return getSqlSession().selectMap("mapper." + id, obj, mapKey);
    }

    public CaseInsensitiveMap selectMap(String id, Object parameterObject, String keyProp, String valueProp) {
        CaseInsensitiveMap resultMap = new CaseInsensitiveMap();
        List<CaseInsensitiveMap> mapList = (List<CaseInsensitiveMap>) selectList(id, parameterObject);
        for(CaseInsensitiveMap map : mapList) {
            resultMap.put(map.get(keyProp), map.get(valueProp));
        }
        return resultMap;
    }
}
