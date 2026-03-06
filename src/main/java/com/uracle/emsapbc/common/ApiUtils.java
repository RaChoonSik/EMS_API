package com.uracle.emsapbc.common;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.validator.routines.EmailValidator;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.opencsv.CSVWriter;
import com.uracle.emsapbc.base.exception.ApiException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ApiUtils {

	/**
	 * 바이트 열을 String으로 변환한다.
	 */
	public static String getString(byte[] bytes) {
		return new String(bytes);
	}

	/**
	 * 년도를 리턴(yyyyMMdd)
	 */
	public static String getShortDateString() {
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMdd", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}
	
	/**
	 * 년도를 리턴(yyMMdd)
	 */
	public static String getShortDateStringYY() {
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyMMdd", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}

	/**
	 * 년도를 리턴(yyyyMMddHH24)
	 */
	public static String getShortDateStringYYMMDDHH24() {
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMddHH", java.util.Locale.KOREA);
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
	 * 현재 시간 리턴 (HHmm)
	 */
	public static String getShortTimeStringHHmm() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("HHmm", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}	
	
	/**
	 * 현재 시간 리턴 (HHmmss)
	 */
	public static String getShortTimeStringHHmmss() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("HHmmss", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date());
	}	
	
	/**
	 * yyyyMMddHHmmss
	 */
	public static String getLongTimeP14String() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("yyyyMMddHHmmss", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date()).substring(0,14);
	}
	
	/**
	 * yyyyMMddHHmmssSSS
	 */
	public static String getLongTimeP17String() {
		java.text.SimpleDateFormat formatter =
			new java.text.SimpleDateFormat ("yyyyMMddHHmmssSSS", java.util.Locale.KOREA);
		return formatter.format(new java.util.Date()).substring(0,17);
	}

	
	public static String addMinuteForSystemTimeP17String(int min) {

		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMddHHmmssSSS", java.util.Locale.KOREA);
		Date date = new Date();
    	Calendar cal = Calendar.getInstance();
    	cal.setTime(date);
    	cal.add(Calendar.MINUTE, min);

    	return  formatter.format(cal.getTime());
	}

	public static String addMinuteForTimeP17String(String time, int min) throws Exception {

		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMddHHmmssSSS", java.util.Locale.KOREA);
		
    	Calendar cal = Calendar.getInstance();
    	try {
    		
			cal.setTime(formatter.parse(time));
		} catch (java.text.ParseException e) {
			throw e;
		}
    	cal.add(Calendar.MINUTE, min);

    	return  formatter.format(cal.getTime());
	}
	
	
	public static String addMonthForSystemTimeP17String(int month) {

		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMddHHmmssSSS", java.util.Locale.KOREA);
		Date date = new Date();
    	Calendar cal = Calendar.getInstance();
    	cal.setTime(date);
    	cal.add(Calendar.MONTH, month);

    	return  formatter.format(cal.getTime());
	}	
	
	/*
	 * 인자 t1이 t2보다 큰값이라면 TRUE, 그렇지 않다면 FALSE 
	 */
	public static boolean compareTextTime(String t1, String t2) throws Exception {
		
		java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat ("yyyyMMddHHmmssSSS", java.util.Locale.KOREA);
		Date date1 = new Date(formatter.parse(t1).getTime());
		Date date2 = new Date(formatter.parse(t2).getTime());
		
		int compare = date1.compareTo(date2);
		
		if (compare > 0) {

			return Boolean.TRUE;
		} else {
			
			return Boolean.FALSE;
		}
	}
	
	
	public static boolean isNull(String str) {

		if (null == str || "".equals(str) || "null".equalsIgnoreCase(str)) {

			return true;
		}

		return false;
	}

    public static JSONObject stringToJson(String str) {

    	JSONParser jsonParser = new JSONParser();

        Object obj;
		try {
			obj = jsonParser.parse(str);

			return (JSONObject) obj;
		} catch (ParseException e) {
			;
		}

		return null;
    }

    
    public static String getDayOfWeek() {
    	
    	Calendar cal = Calendar.getInstance();
    	int d = cal.get(Calendar.DAY_OF_WEEK);
    	
    	switch(d) {
    	case 1:
    		return "S";
    	case 2:
    		return "M";
    	case 3:
    		return "T";
    	case 4:
    		return "W";
    	case 5:
    		return "H";
    	case 6:
    		return "F";
    	case 7:
    		return "D";
    	}
    	
    	return "";
    }
    
    
    public static String getServerIp() throws Exception {
    	
    	InetAddress local = null;
    	try {
    		local = InetAddress.getLocalHost();
    	} catch (UnknownHostException e) {
    		throw e;
    	}
    	
    	if (local == null) {
    		return "";
    	} else {
    		
    		String ip = local.getHostAddress();
    		return ip;
    	}
    	
    }
    
    
    public static String getMd5(String input) throws Exception{
    	
    	try {
			MessageDigest msgDst = MessageDigest.getInstance("MD5");
			byte[] msgArr = msgDst.digest(input.getBytes());
			BigInteger bi = new BigInteger(1, msgArr);
			String hshtxt = bi.toString(16);
			while (hshtxt.length() < 32) {
				hshtxt = "0" + hshtxt;
			}
			
			return hshtxt;
		} catch (NoSuchAlgorithmException e) {
			String msg = "Token 발행중 에러가 발생하였습니다.";
			log.error(msg);
			throw new ApiException(msg);
		}
    	
    }
    
    
    
    /**
     * 날짜 유효성체크
     *
     * @param checkFormat
     * @param checkDate
     * @return
     */
    public static boolean isValidDate(String checkFormat , String checkDate) {
        try {
            SimpleDateFormat dateFormatParser = new SimpleDateFormat(checkFormat); //검증할 날짜 포맷 설정
            dateFormatParser.setLenient(false); //false일경우 처리시 입력한 값이 잘못된 형식일 시 오류가 발생
            dateFormatParser.parse(checkDate); //대상 값 포맷에 적용되는지 확인
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * email주소 유효성 체크
     * true = OK
     * @param email
     * @return
     */
    public static boolean isValidEmail(String email) {

    	return EmailValidator.getInstance().isValid(email);
    }


    /**
     * 전화번호 유효성체크
     * true = OK
     * @param number
     * @return
     */
    public static boolean isValidPhoneNumber(String number) {
        Pattern pattern = Pattern.compile("\\d{2,3}-\\d{3,4}-\\d{4}");
        Matcher matcher = pattern.matcher(number);
        if (matcher.matches()) {

            return true;
        } else {

            return false;
        }
    }
    
    
	public static String makeCsvFile(String filePath,  List<String> headerList, List<String[]> data) throws Exception {
		 
		
		try { 
			
			FileOutputStream fos =  new FileOutputStream(filePath + ".csv");
			Writer fw = new OutputStreamWriter(fos,"UTF-8");
			CSVWriter writer = new CSVWriter(fw, ',', 
					CSVWriter.NO_QUOTE_CHARACTER, 
					CSVWriter.DEFAULT_ESCAPE_CHARACTER, 
					CSVWriter.DEFAULT_LINE_END);
			
//			String[] header = headerList.toArray(new String[0]);
//			writer.writeNext(header); 
			 
			if(data.size() > 0 ) {
				String[] header = headerList.toArray(new String[0]);
				writer.writeNext(header); 
				writer.writeAll(data);
			}
			 
			writer.close(); 
		} catch (IOException e) {  
			throw e;
		}
		
		return filePath;
	}
	
	public static void makeFinFile(String filePath) throws Exception {
		 
		try { 
			
			FileOutputStream fos =  new FileOutputStream(filePath + ".FIN");
			Writer fw = new OutputStreamWriter(fos,"UTF-8");
			fw.close();
		} catch (IOException e) {  
			throw e;
		}
	}
	
	public static void fileMover(String oldFile, String newFile) throws Exception {
		
		try {

			File src = new File(oldFile);
			File dst = new File(newFile);
			
			src.renameTo(dst);
		} catch (Exception e) {
			throw e;
		}
		
	}
	
    public static void convertEncoding(String inputFilePath, String outputFilePath) {
		  try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(inputFilePath), "EUC-KR"));
				BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outputFilePath), "UTF-8"))){
				String line;
				while((line = reader.readLine()) != null) {
					writer.write(line);
					writer.newLine();
				}
			  
		  } catch (IOException e) {
			  log.info(e.getMessage());
		  }
    }
    
    public static void makeZip(String filePath, String fileNm , List<String> fileNames) throws Exception{

        File zipFile = new File(filePath, fileNm + ".zip");
        byte[] buf = new byte[4096];

        try(ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipFile))){
            for(String fileName : fileNames){
                File file = new File(filePath, fileName);

                try(FileInputStream in = new FileInputStream(file)){
                     ZipEntry zf = new ZipEntry(file.getName());
                     out.putNextEntry(zf);
                     int len = 0;
                     while((len = in.read(buf)) > 0) {
                         out.write(buf, 0, len);
                     }

                     out.closeEntry();
                }
            }
         }
    }
	
}
