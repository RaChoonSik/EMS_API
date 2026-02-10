package com.uracle.emsapbc.model.outbound;


import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter @Setter
public class ObQmsSchdl{
    
    protected int id;
    protected int qtId;
    protected String sectionType;
    protected String schType;
    protected String schSeq;
    protected String exeWeekSchDate;
    protected String exeMonthSchDate;
    protected String exeDate;
    protected String exeSchTime;
    protected String exeImdtlCw;
    protected String dnloadYn;
    protected String useYn;
    protected String delYn;
    
    
    
    public String toStringJson() {
        return ReflectionToStringBuilder.toString(this, ToStringStyle.JSON_STYLE, true, false);
   }

   public String toString() {
	   return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
   }

}
