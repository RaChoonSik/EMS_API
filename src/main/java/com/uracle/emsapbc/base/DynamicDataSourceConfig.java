package com.uracle.emsapbc.base;

import javax.sql.DataSource;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import kr.co.sict.crypto.EncryptAccUtil;
import lombok.extern.slf4j.Slf4j;

@Configuration
@MapperScan(basePackages = {"conf.mapper.oracle"}, sqlSessionFactoryRef = "SqlSessionFactory")
@Slf4j
public class DynamicDataSourceConfig {
	
	@Value("${db.server}")  
    private String dbServer;
	
	
	@Value("${spring.datasource.driver-class-name}")  
    private String dbClassNm;
	
	@Value("${spring.datasource.url}")  
    private String datasourceUrl;
	
	@Value("${spring.datasource.username}")  
    private String datasourceUser;
	
	@Value("${spring.datasource.password}")  
    private String datasourcePwd;
	
    // 서비스용 동적 데이터 소스 (MariaDB, Oracle, PostgreSQL 중 하나 선택)
    @Bean(name = "rdbDataSource")
    public DataSource dynamicDataSource() {

        String password = datasourcePwd;
        password = password.trim();
        log.debug("LOAD dbType: {}, username: {}, password: {}", dbServer, datasourceUser, password);
        password = EncryptAccUtil.decrypt(password);
        log.debug("DEC  dbType: {}, username: {}, password: {}", dbServer, datasourceUser, password);

        // DataSourceBuilder로 동적 데이터 소스 생성
        return DataSourceBuilder.create()
                .url(datasourceUrl)
                .driverClassName(dbClassNm)
                .username(datasourceUser)
                .password(password)
                .build();
    }

}

