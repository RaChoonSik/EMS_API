package com.uracle.emsapbc.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ListReceiveYn {
	
	private List<ReceiveYn> listReceiveYn;
}

