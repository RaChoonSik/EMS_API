package com.uracle.emsapbc.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class RealSendMail {
	private String bizkey;
	private String aliasno;
	private String id;
	private String name;
	private String email;
	private String sendname;
	private String sendemail;
	private String subject;
	private String enckey="";
	private String senddt="";
	private String contents=""; 
    
	private String map1="";
	private String map2="";
	private String map3="";
	private String map4="";
	private String map5="";
	private String map6="";
	private String map7="";
	private String map8="";
	private String map9="";
	private String map10="";
	private String map11="";
	private String map12="";
	private String map13="";
	private String map14="";
	private String map15="";
	private String map16="";
	private String map17="";
	private String map18="";
	private String map19="";
	private String map20="";
	private String map21="";
	private String map22="";
	private String map23="";
	private String map24="";
	private String map25="";
	private String map26="";
	private String map27="";
	private String map28="";
	private String map29="";
	private String map30="";
	private String param0="";
	private String param1="";
	private String param2="";
	private String param3="";
	private String param4="";
	private String param5="";
	private String attachFile01="";
	private String attachFile02="";
	private String attachFile03="";
	private String attachFile04="";
	private String attachFile05="";
	Map<String, Object> metadata; 
	private String totcnt;
	List<Map<String, Object>> itemlist;
}

