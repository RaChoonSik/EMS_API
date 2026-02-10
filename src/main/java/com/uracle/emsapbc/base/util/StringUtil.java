package com.uracle.emsapbc.base.util;


import java.net.InetAddress;
import java.net.UnknownHostException;


public class StringUtil {
	
	public StringUtil() {}
	 
	/**
	 * 문자열을 바이트 열로 변환한다.
	 * @param string 문자열
	 */
	public static byte[] getBytes(String string) {
		return string.getBytes();
	}
	
	/**
	 * 바이트 열을 String으로 변환한다.
	 */
	public static String getString(byte[] bytes) {
		return new String(bytes);
	}
	
	/**
	 * 바이트 열을 String으로 변환한다.
	 */
	public static String getString(byte[] bytes, int offset, int length) {
		return new String(bytes, offset, length);
	}
	
	/**
	 * 년도를 리턴(yyyyMMdd)
	 */
	public static String getShortDateString() {
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMdd", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}
	
	/**
	 * 일자를 리턴(dd)
	 */
	public static String getDateDayString() {
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("dd", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}
	
	/**
	 * 현재 시간 리턴 (HHmmss)
	 */
	public static String getShortTimeString() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("HHmmss", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}

	/**
	 * 현재 시간 리턴 (HHmmssSS)
	 */
	public static String getLongTimeString() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("HHmmssSS", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date()).substring(0,8);
	}	
	
	/**
	 * 현재 시간 리턴 (HHmmss.SS)
	 */
	public static String getLongTimeP9String() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("HHmmss.SS", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date()).substring(0,9);
	}

	/**
	 * yyyyMMddHHmmssSS
	 */
	public static String getLongTimeP16String() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("yyyyMMddHHmmssSS", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date()).substring(0,16);
	}
	
	/**
	 * yyyy/MM/dd/ HH:mm:ss.SS
	 */
	public static String getLongTimeP16StringFormated() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("yyyy/MM/dd HH:mm:ss.SSS", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}
	
	/**
	 * HostName 리턴
	 * @return
	 * @throws UnknownHostException
	 */
	public static String getHostName() throws UnknownHostException{
		return InetAddress.getLocalHost().getHostName();
	}		

	/**
	 * 시스템 IP Address 리턴
	 * @return
	 * @throws UnknownHostException
	 */
	public static String getIpAddress() throws UnknownHostException{
		return InetAddress.getLocalHost().getHostAddress();
	}
	
	/**
	 * 지정된 길이에 맞도록 오른쪽 패딩한 문자열을 반환한다.
	 * 만일 대상 문자열이 깅이보다 클 경우, 원래 문자열을 그냥 반환한다.
	 * @param source 처리 대상 문자열
	 * @param padder 채울(패딩) 문자
	 * @param length 전체 길이
	 * @return
	 */
	public static String rpad(String source, char padder, int length) {
		if (source.length() >= length) {
			return source;
		}
		
		StringBuffer sbuf = new StringBuffer(source);
		
		for (int i = 0; i < (length - source.length()); i++) {
			sbuf.append(padder);
		}
		
		return sbuf.toString();
	}

	public static String rpad(byte[] source, char padder, int length) {
		if (source.length >= length) {
			return getString(source);
		}
		
		StringBuffer sbuf = new StringBuffer(getString(source));
		
		for (int i = 0; i < (length - source.length); i++) {
			sbuf.append(padder);
		}
		
		return sbuf.toString();
	}
	
	/**
	 * 전체 길이에 맞도록 왼쪽 패딩한 문자열을 반환한다.
	 * 만일 대상 문자열이 길이보다 클 경우, 원래 문자열을 그냥 반환한다.
	 * @param source 처리 대상 문자열
	 * @param padder 채울(패딩) 문자
	 * @param length 전체 길이
	 * @return
	 */
	public static String lpad(String source, char padder, int length) {
		if (source.length() >= length) {
			return source;
		}
		
		StringBuffer sbuf = new StringBuffer();
		
		for (int i = 0; i < (length - source.length()); i++) {
			sbuf.append(padder);
		}
		
		sbuf.append(source);
				
		return sbuf.toString();
	}
	
  	/**
     * String의 substring역할(byte단위로 잘라 한글문제 해결. trim처리안함)
     * @param str
     * @param start	시작위치
     * @param len	길이
     * @return
     */
    public static String getStringByLen(String str, int start, int len) {

        return getStringToByte(str.getBytes(), start, start+len, false);

    }

  	/**
     * String의 substring역할(byte단위로 잘라 한글문제 해결. trim처리)
     * @param str
     * @param start	시작위치
     * @param len	길이
     * @return
     */
    public static String getStringByLenTrim(String str, int start, int len) {

        return getStringToByte(str.getBytes(), start, start+len, true);
    }
    
    public static String getStringByLenTrim(String str) {
    	
    	int start = 0;
    	int len = str.length();
        return getStringToByte(str.getBytes(), start, start+len, true);
    }
    
    /**
     * byte 조합후 String으로 리턴 - input에 따라 trim처리
     * @param buff
     * @param post 	시작위치
     * @param end	끝위치
     * @return
     */
    public static String getStringToByte(byte[] buff, int post, int end, boolean bTrim_yn) {

        if (buff.length < post)
            return "";

        if (buff.length < end)
            end = buff.length;

        byte[] byteBuff = new byte[end];
        int x = 0;
        for (int y = post; y < end; y++) {
            byteBuff[x] = buff[y];
            x++;
        }

        String str = new String(byteBuff);
        if(bTrim_yn)	return str.trim();
        else			return str;
    }
    
	/**
	 * 전문 유효값 가져오기
	 * 컬럼 type이 numeric(N), char(S)여부에 따라 S인 경우 trim처리, N인 경우 0을 제거
	 * @param data
	 * @param type ( N, S )
	 * @return data
	 */
	public static String getValidValue(String data, String type) {
		return getValidValue(data, type, "N");
	}
	
	/**
	 * 전문 유효값 가져오기(not null, null 여부 선택 가능)
	 * 컬럼 type이 numeric(N), char(S)여부에 따라 S인 경우 trim처리, N인 경우 0을 제거
	 * not null인 경우 리턴값 길이가 0이면 N(0), S(" ") return
	 * @param data
	 * @param type ( N, S )
	 * @param null_yn (Y : not null, N : null)
	 * @return data
	 */
	public static String getValidValue(String data, String type, String null_yn) {
		String sReturn = "";
		
		if("N".equals(type))
		{
			if("".equals(data.trim()) || data == null)
			{
				sReturn = "";	
			}
			else
			{
				long lTemp = Long.parseLong(data);
				if(lTemp != 0)	sReturn = String.valueOf(lTemp);	
				else 			sReturn = "";
			}

			if("Y".equals(null_yn))
			{
				if(sReturn.length()	== 0)	sReturn = "0";
			}
		}
		else
		{
			sReturn = data.trim();
			if("Y".equals(null_yn))
			{
				if(sReturn.length()	== 0)	sReturn = " ";
			}
		}
		
		return sReturn;
	}	
	
	
	public static boolean isNull(String str) {
		
		if (null == str || "".equals(str)) {
			
			return true;
		}
		
		return false;
	}
	
	public static String nullToBlank(String str) {
		
		if (isNull(str)) {
			
			return "";
		}
		
		return str;
	}
	
	
	public static int getDataCnt(byte[] rcvCom) {
		
		return Integer.parseInt(getString(rcvCom,         32   ,	2  ));
	}

	
	public static int getDataCntRcv(byte[] rcvCom) {
		
		return Integer.parseInt(getString(rcvCom,         110   ,	5  ));
	}


	public static String endString(String str1, String str2) {
		
		return str1.concat(str2);
	}
	
	public static String CRLF() {
		
		return "\r\n";
	}
	
	
	public static String defaultIfBlank(String str1, String str2) {
		
		if (str1.isEmpty()) {
			return str2;
		}
		
		return str1;
	}
	
	
	
}
