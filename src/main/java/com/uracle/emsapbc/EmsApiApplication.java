package com.uracle.emsapbc;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.uracle.emsapbc.base.util.StringUtil;
import com.uracle.emsapbc.common.ApiUtils;
import com.uracle.emsapbc.common.Const;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@ComponentScan(basePackages = "com.uracle.emsapbc")
@EnableAspectJAutoProxy
@EnableScheduling
@ImportResource("file:///${spring.task.file}")
@Slf4j
public class EmsApiApplication extends SpringBootServletInitializer {

	/**
     * 스프링부트 단독실행시 수행
     *
     * @param args
     */
	public static void main(String[] args) {
		
		setConfigLocation();
		SpringApplication.run(EmsApiApplication.class, args);
	}

	/**
     * war 배포후 WAS에서 실행시 수행
     */
	@Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        setConfigLocation();
        return application.sources(EmsApiApplication.class);
    }

	private static void setConfigLocation() {
		
		String homeDir = System.getProperty("emsapbc.home");
        log.info("emsapbc.home = " + homeDir);
        
        homeDir = StringUtil.endString(homeDir, "/");

        System.setProperty("spring.config.location", homeDir + "/conf/application.properties");
    }

}
