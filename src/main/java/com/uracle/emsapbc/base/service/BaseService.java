package com.uracle.emsapbc.base.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.ibatis.session.ResultHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;

import com.uracle.emsapbc.base.dao.BaseDao;
import com.uracle.emsapbc.base.exception.ApiException;


/**
 * 공통처리 서비스 구현체.
 */
@Service
public class BaseService {
	
	@Autowired
	protected BaseDao baseDao;

	protected void isNullException(Object value, String errorMsg) throws Exception {
		Optional
		.ofNullable(value)
		.orElseThrow(() -> new ApiException(errorMsg));
	}

    public int insert(String id) {
        return baseDao.insert(id);
    }

    public int insert(String id, Object obj) {
        return baseDao.insert(id, obj);
    }

    public int insert(String id, Map<String, Object> paramMap) {
        return baseDao.insert(id, paramMap);
    }

    public int update(String id) {
        return baseDao.update(id);
    }

    public int update(String id, Object obj) {
        return baseDao.update(id, obj);
    }

    public int update(String id, Map<String, Object> paramMap) {
        return baseDao.update(id, paramMap);
    }

    public int delete(String id) {
        return baseDao.delete(id);
    }

    public int delete(String id, Object obj) {
        return baseDao.delete(id, obj);
    }

    public int delete(String id, Map<String, Object> paramMap) {
        return baseDao.delete(id, paramMap);
    }

    public void select(String id, Object obj, ResultHandler resultHandler) {
        baseDao.select(id, obj, resultHandler);
    }

    public Object selectOne(String id) {
        return baseDao.selectOne(id);
    }

    public Object selectOne(String id, Object obj) {
        return baseDao.selectOne(id, obj);
    }

    public Object selectOne(String id, Map<String, Object> paramMap) {
        return baseDao.selectOne(id, paramMap);
    }

    public <E> List<E> selectList(String id) {
        return (List<E>) baseDao.selectList(id);
    }

    public <E> List<E> selectList(String id, Object obj) {
        return (List<E>) baseDao.selectList(id, obj);
    }

    public <E> List<E> selectList(String id, Map<String, Object> paramMap) {
        return (List<E>) baseDao.selectList(id, paramMap);
    }

    public <K, V> Map<K, V> selectMap(String id, String mapKey) {
        return baseDao.selectMap(id, mapKey);
    }

    public <K, V> Map<K, V> selectMap(String id, Object obj, String mapKey) {
        return baseDao.selectMap(id, obj, mapKey);
    }

    @Transactional
    public int insertList(String id, MultiValueMap<String, Object> paramMap) {
        int result = 0;
        int maxSize = 0;

        Set<String> keySet = paramMap.keySet();

        //배열의 크기를 읽어옴
        for(String key : keySet) {
            int size = paramMap.get(key).size();
            if(maxSize < size) {
                maxSize = size;
            }
        }

        Map<String,Object> insertMap = new HashMap<>();
        List<Object> tempList = null;
        for(int i = 0; i<maxSize; i++) {
            for(String key : keySet) {
                tempList = paramMap.get(key);
                //단일 조건으로 받아온 객체는 size가 1임
                if(tempList.size() > 1) {
                    insertMap.put(key, tempList.get(i));
                } else {
                    insertMap.put(key, tempList.get(0));
                }
            }
            // 정리된 Map 객체로 업데이트
            result = baseDao.insert(id, insertMap);
            insertMap.clear();
        }
        return result;
    }

    @Transactional
    public int updateList(String id, MultiValueMap<String, Object> paramMap) {
        int result = 0;
        int maxSize = 0;

        Set<String> keySet = paramMap.keySet();

        //배열의 크기를 읽어옴
        for(String key : keySet) {
            int size = paramMap.get(key).size();
            if(maxSize < size) {
                maxSize = size;
            }
        }

        Map<String,Object> updateMap = new HashMap<>();
        List<Object> tempList = null;
        for(int i = 0; i<maxSize; i++) {
            for(String key : keySet) {
                tempList = paramMap.get(key);
                //단일 조건으로 받아온 객체는 size가 1임
                if(tempList.size() > 1) {
                    updateMap.put(key, tempList.get(i));
                } else {
                    updateMap.put(key, tempList.get(0));
                }
            }
            // 정리된 Map 객체로 업데이트
            result = baseDao.update(id, updateMap);
            updateMap.clear();
        }
        return result;
    }

    public int[] delete(String[] idArray, Map<String, Object> paramMap) {
        int length = (idArray == null) ? 0 : idArray.length;
        int[] rowCountArray = new int[length];
        Arrays.fill(rowCountArray, 0);

        for(int i = 0; i < length; i++) {
            rowCountArray[i] = baseDao.delete(idArray[i], paramMap);
        }

        return rowCountArray;
    }

    @Transactional
    public int deleteList(String id, MultiValueMap<String, Object> paramMap) {
        int result = 0;
        int maxSize = 0;

        Set<String> keySet = paramMap.keySet();

        //배열의 크기를 읽어옴
        for(String key : keySet) {
            int size = paramMap.get(key).size();
            if(maxSize < size) {
                maxSize = size;
            }
        }

        Map<String,Object> deleteMap = new HashMap<>();
        List<Object> tempList = null;
        for(int i = 0; i<maxSize; i++) {
            for(String key : keySet) {
                tempList = paramMap.get(key);
                //단일 조건으로 받아온 객체는 size가 1임
                if(tempList.size() > 1) {
                    deleteMap.put(key, tempList.get(i));
                } else {
                    deleteMap.put(key, tempList.get(0));
                }
            }
            // 정리된 Map 객체로 업데이트
            result = baseDao.delete(id, deleteMap);
            deleteMap.clear();
        }
        return result;
    }

    @Transactional
    public int[] deleteList(String[] idArray, MultiValueMap<String, Object> paramMap) {
        int length = (idArray == null) ? 0 : idArray.length;
        int[] rowCountArray = new int[length];
        int maxSize = 0;
        Arrays.fill(rowCountArray, 0);

        Set<String> keySet = paramMap.keySet();

        //배열의 크기를 읽어옴
        for(String key : keySet) {
            int size = paramMap.get(key).size();
            if(maxSize < size) {
                maxSize = size;
            }
        }

        Map<String,Object> deleteMap = new HashMap<>();
        List<Object> tempList = null;
        for(int i = 0; i<maxSize; i++) {
            for(String key : keySet) {
                tempList = paramMap.get(key);
                //단일 조건으로 받아온 객체는 size가 1임
                if(tempList.size() > 1) {
                    deleteMap.put(key, tempList.get(i));
                } else {
                    deleteMap.put(key, tempList.get(0));
                }
            }
            // 정리된 Map 객체로 업데이트
            for(int j = 0; j < length; j++) {
                  rowCountArray[j] = baseDao.delete(idArray[j], deleteMap);
            }
            deleteMap.clear();
        }
        return rowCountArray;
    }
}
