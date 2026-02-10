package com.uracle.emsapbc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.uracle.emsapbc.base.ApiInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

	@Autowired
	private ApiInterceptor apiIntercepter;
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {

		registry.addInterceptor(apiIntercepter)
		.addPathPatterns("/*")
		.addPathPatterns("/rest/*")
		.addPathPatterns("/rest/*/*")
		.addPathPatterns("/rest/*/*/*")
		.excludePathPatterns("/rest/*.ums");
	}

}
