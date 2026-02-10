package com.uracle.emsapbc.model;


import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;


@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiLog {
	

	protected String transDt;
     
	protected String uri;

	protected String reqVal;
    
	protected String respVal;
}
