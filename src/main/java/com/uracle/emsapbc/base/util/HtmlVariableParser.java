package com.uracle.emsapbc.base.util;

import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

public class HtmlVariableParser {

    /**
     * HTML 내의 ${...} 패턴을 분석하여 변수 매핑 정보를 반환합니다.
     * @param htmlContents 분석할 HTML 문자열
     * @return 파싱 결과 객체 (Map 리스트, 키 문자열, SQL Alias 포함)
     */
    public static ParseResult parse(String htmlContents) {
        if (htmlContents == null || htmlContents.isEmpty()) {
            return new ParseResult();
        }

        // 1. 정규식: ${영문, 숫자, 마침표} 패턴 추출 (한글, 특수문자, 공백 제외)
        Pattern pattern = Pattern.compile("\\$\\{([a-zA-Z0-9.]+)\\}");
        Matcher matcher = pattern.matcher(htmlContents);

        Set<String> uniqueKeys = new LinkedHashSet<>(); // 순서 보장 및 중복 제거
        while (matcher.find()) {
            String key = matcher.group(1).trim();
            // 공백이 포함되어 있지 않은 경우만 수집
            if (!key.contains(" ") && !key.isEmpty()) {
                uniqueKeys.add(key);
            }
        }

        // 2. 최대 30개 제한
        List<String> keyList = uniqueKeys.stream()
                .limit(30)
                .collect(Collectors.toList());

        return new ParseResult(keyList);
    }

    /**
     * 결과 데이터를 담기 위한 내부 클래스
     */
    public static class ParseResult {
        private final List<Map<String, String>> mappingList = new ArrayList<>();
        private String simpleKeys = "";
        private String sqlAlias = "";

        public ParseResult() {}

        public ParseResult(List<String> keys) {
            StringJoiner sjSimple = new StringJoiner(", ");
            StringJoiner sjAlias = new StringJoiner(", ");

            for (int i = 0; i < keys.size(); i++) {
                String key = keys.get(i);
                String mapNo = "MAP" + (i + 1);

                // 1. 매핑 리스트 생성
                Map<String, String> item = new HashMap<>();
                item.put("key", key);
                item.put("map", mapNo);
                mappingList.add(item);

                // 2. 단순 키 문자열
                sjSimple.add(key);

                // 3. SQL Alias 문자열 (DATA.MAP1 AS CUST.NAME 형태로 수정)
                // 만약 CUST.NAME 처럼 마침표가 들어간 Alias를 MariaDB에서 쓸 때 에러가 나면 
                // key 대신 '\"' + key + '\"' 를 사용하여 따옴표로 감쌀것.
                sjAlias.add("DATA." + mapNo + " AS " + key);
            }
            this.simpleKeys = sjSimple.toString();
            this.sqlAlias = sjAlias.toString();
        }

        public List<Map<String, String>> getMappingList() { return mappingList; }
        public String getSimpleKeys() { return simpleKeys; }
        public String getSqlAlias() { return sqlAlias; }
    }
}