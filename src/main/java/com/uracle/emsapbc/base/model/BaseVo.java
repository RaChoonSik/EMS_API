package com.uracle.emsapbc.base.model;

import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Range;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.uracle.emsapbc.base.model.Groups.list;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseVo {

	protected String language ="ko";

	public String apiUrl;
	public String apiNm;
	public String comCd;
	public String logId;
	
	@Range(min = 0, max =30,groups = {list.class})
	@NotNull(groups = {list.class})
	protected Integer limit;
	@Range(min = 0, max =1000,groups = {list.class})
    @NotNull(groups = {list.class})
	protected Integer nowPage;
	@NotNull(groups = {list.class})
	protected String searchStartDt;
	@NotNull(groups = {list.class})
	protected String searchEndDt;

	
    public String toStringJson() {
        return ReflectionToStringBuilder.toString(this, ToStringStyle.JSON_STYLE, true, false);
   }

   public String toString() {
	   return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
   }

	public String getLanguage() {
		return language;
	}
	
	public void setLanguage(String language) {
		this.language = language;
	}
	
	public Integer getLimit() {
		return limit;
	}
	
	public void setLimit(Integer limit) {
		this.limit = limit;
	}
	
	public Integer getNowPage() {
		return nowPage;
	}
	
	public void setNowPage(Integer nowPage) {
		this.nowPage = nowPage;
	}
	
	public String getSearchStartDt() {
		return searchStartDt;
	}
	
	public void setSearchStartDt(String searchStartDt) {
		this.searchStartDt = searchStartDt;
	}
	
	public String getSearchEndDt() {
		return searchEndDt;
	}
	
	public void setSearchEndDt(String searchEndDt) {
		this.searchEndDt = searchEndDt;
	}


}
