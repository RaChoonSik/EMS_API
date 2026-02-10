package com.uracle.emsapbc.base.util;

import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.time.FastDateFormat;

public class DateUtil extends DateUtils{

	public static String getToDate() {
	    Date currentTime = new Date();
	    SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
	    return formatter.format(currentTime);
	}

	public static String getToTime() {
	    Date currentTime = new Date();
	    SimpleDateFormat formatter = new SimpleDateFormat("HHmmss");
	    return formatter.format(currentTime);
	}

	private static final DateFormatSymbols defaultDFS = new DateFormatSymbols(Locale.getDefault());

    /** DateFormat 패턴 - MIME(SMPT Date Header) 포맷 (EEE, dd MMM yyyy HH:mm:ss Z) */
    public static final String PATTERN_SMTP_DATETIME = "EEE, dd MMM yyyy HH:mm:ss Z";

    public static Date addTime(Date date, String sday, String shour, String smin, String ssec) {
        long term;
        long day = Long.parseLong(sday);
        long hour = Long.parseLong(shour);
        long min = Long.parseLong(smin);
        long sec = Long.parseLong(ssec);
        term = (day * 24L * 60L * 60L * 1000L) + (hour * 60L * 60L * 1000L) + (min * 60L * 1000L) + (sec * 1000L);
        return(new Date(date.getTime() + term));
    }

    public synchronized static String dateToString(String pattern, Date date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern, defaultDFS);
        return(dateFormat.format(date));
    }

    public static String getTermBeforeTm(Date date, int term) {
        Date dateBefore = new Date(date.getTime() - term * 1000L);
        String today = DateUtil.dateToString("yyyyMMdd", date);
        String before = DateUtil.dateToString("yyyyMMdd", dateBefore);
        return (today.equals(before)) ? DateUtil.dateToString("HHmmss", dateBefore) : "000000";
    }

    public static Date toDate(String dateString, String pattern) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        formatter.setTimeZone(TimeZone.getDefault());

        return formatter.parse(dateString);
    }

    public static String format(Date date, String pattern) {
        return DateFormatUtils.format(date, pattern);
    }

    public static String format(long millis, String pattern) {
        return DateFormatUtils.format(millis, pattern);
    }

    public static String convertFormat(String dateString, String fromPattern, String toPattern) throws ParseException {
        return format(toDate(dateString, fromPattern), toPattern);
    }

    public static String addSeconds(String dateString, int amount, String pattern) throws ParseException {
        return format(addSeconds(toDate(dateString.substring(0, pattern.length()), pattern), amount), pattern);
    }

    public static String addSeconds(int amount, String pattern) throws ParseException {
        return format(addSeconds(new Date(), amount), pattern);
    }

    public static String addMinutes(Date date, int amount, String pattern) throws ParseException {
        return format(addMinutes(date, amount), pattern);
    }

    public static String addMinutes(String dateString, int amount, String pattern) throws ParseException {
        return format(addMinutes(toDate(dateString.substring(0, pattern.length()), pattern), amount), pattern);
    }

    public static String addMinutes(int amount, String pattern) throws ParseException {
        return format(addMinutes(new Date(), amount), pattern);
    }

    /**
     * 주어진 일시에 지정된 시간만큼 더한 일시를 가져온다.
     *
     * <pre>
     * DateUtil.addHours("20140301090035", 1, "yyyyMMddHHmmss")  = "20140301100035"  // 1시간 더함
     * DateUtil.addHours("20140301090035", -1, "yyyyMMddHHmmss") = "20140301080035"  // 1시간 뺌
     * </pre>
     *
     * @param dateString 일시 문자열
     * @param amount 시간
     * @param pattern DateFormat 패턴
     * @return 지정된 시간만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addHours(String dateString, int amount, String pattern) throws ParseException {
        return format(addHours(toDate(dateString.substring(0, pattern.length()), pattern), amount), pattern);
    }

    /**
     * 현재일시에 지정된 시간만큼 더한 일시를 가져온다.
     *
     * <pre>
     * // 현재일시 : "20140301000035"
     * DateUtil.addHours(1, "yyyyMMddHHmmss")  = "20140301100035"  // 1시간 더함
     * DateUtil.addHours(-1, "yyyyMMddHHmmss") = "20140300900035"  // 1시간 뺌
     * </pre>
     *
     * @param amount 시간
     * @param pattern DateFormat 패턴
     * @return 지정된 시간만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addHours(int amount, String pattern) throws ParseException {
        return format(addHours(new Date(), amount), pattern);
    }

    /**
     * 주어진 일시에 지정된 일만큼 더한 일시를 가져온다.
     *
     * <pre>
     * DateUtil.addDays("20140301090035", 1, "yyyyMMddHHmmss")  = "20140302090035"  // 1일 더함
     * DateUtil.addDays("20140301090035", -1, "yyyyMMddHHmmss") = "20140228090035"  // 1일 뺌
     * </pre>
     *
     * @param dateString 일시 문자열
     * @param amount 일
     * @param pattern DateFormat 패턴
     * @return 지정된 일만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addDays(String dateString, int amount, String pattern) throws ParseException {
        return format(addDays(toDate(dateString.substring(0, pattern.length()), pattern), amount), pattern);
    }

    /**
     * 현재 일시에 지정된 일만큼 더한 일시를 가져온다.
     *
     * <pre>
     * // 현재일시 : "20140302090035"
     * DateUtil.addDays(1, "yyyyMMddHHmmss")  = "20140303090035"  // 1일 더함
     * DateUtil.addDays(-1, "yyyyMMddHHmmss") = "20140301090035"  // 1일 뺌
     * </pre>
     *
     * @param amount 일
     * @param pattern DateFormat 패턴
     * @return 지정된 일만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addDays(int amount, String pattern) throws ParseException {
        return format(addDays(new Date(), amount), pattern);
    }

    /**
     * 주어진 일시에 지정된 달만큼 더한 일시를 가져온다.
     *
     * <pre>
     * DateUtil.addMonths("20140301090035", 1, "yyyyMMddHHmmss")  = "20140401090035"  // 1달 더함
     * DateUtil.addMonths("20140301090035", -1, "yyyyMMddHHmmss") = "20140201090035"  // 1달 뺌
     * </pre>
     *
     * @param dateString 일시 문자열
     * @param amount 달
     * @param pattern DateFormat 패턴
     * @return 지정된 달만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addMonths(String dateString, int amount, String pattern) throws ParseException {
        return format(addMonths(toDate(dateString.substring(0, pattern.length()), pattern), amount), pattern);
    }

    /**
     * 현재 일시에 지정된 달만큼 더한 일시를 가져온다.
     *
     * <pre>
     * // 현재일시 : "20140301090035"
     * DateUtil.addMonths(1, "yyyyMMddHHmmss")  = "20140401090035"  // 1달 더함
     * DateUtil.addMonths(-1, "yyyyMMddHHmmss") = "20140201090035"  // 1달 뺌
     * </pre>
     *
     * @param amount 달
     * @param pattern DateFormat 패턴
     * @return 지정된 달만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addMonths(int amount, String pattern) throws ParseException {
        return format(addMonths(new Date(), amount), pattern);
    }

    /**
     * 주어진 일시에 지정된 년만큼 더한 일시를 가져온다.
     *
     * <pre>
     * DateUtil.addYears("20140301090035", 1, "yyyyMMddHHmmss")  = "20150301090035"  // 1년 더함
     * DateUtil.addYears("20140301090035", -1, "yyyyMMddHHmmss") = "20130301090035"  // 1년 뺌
     * </pre>
     *
     * @param dateString 일시 문자열
     * @param amount 년
     * @param pattern DateFormat 패턴
     * @return 지정된 년만큼 더한 일시
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static String addYears(String dateString, int amount, String pattern) throws ParseException {
        return format(addYears(toDate(dateString.substring(0, pattern.length()), pattern), amount), pattern);
    }

    /**
     * 주어진 두 일시 간의 시간차(단위: 초)를 가져온다.
     *
     * <pre>
     * DateUtil.differenceSeconds(&quot;20140301090035&quot;, &quot;20140301085935&quot;, "yyyyMMddHHmmss") = 60 // 초
     * </pre>
     *
     * @param fromDate 시작일시
     * @param toDate 종료일시
     * @param pattern DateFormat 패턴
     * @return 두 일시의 시간차 (단위: 초)
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static long differenceSeconds(String fromDate, String toDate, String pattern) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        formatter.setTimeZone(TimeZone.getDefault());
        return Math.abs(formatter.parse(fromDate).getTime() - formatter.parse(toDate).getTime()) / 1000;
    }

    /**
     * 주어진 두 일시 간의 시간차(단위: 분)를 가져온다.
     *
     * <pre>
     * DateUtil.differenceMinutes(&quot;20140301090035&quot;, &quot;20140301080000&quot;, "yyyyMMddHHmmss") = 60 // 분
     * </pre>
     *
     * @param fromDate 시작일시
     * @param toDate 종료일시
     * @param pattern DateFormat 패턴
     * @return 두 일시의 시간차 (단위: 분)
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static long differenceMinutes(String fromDate, String toDate, String pattern) throws ParseException {
        return differenceSeconds(fromDate, toDate, pattern) / 60;
    }

    /**
     * 주어진 두 일시 간의 시간차(단위: 시간)를 가져온다.
     *
     * <pre>
     * DateUtil.differenceHours(&quot;20140301090035&quot;, &quot;20140301080000&quot;, "yyyyMMddHHmmss") = 1 // 시간
     * </pre>
     *
     * @param fromDate 시작일시
     * @param toDate 종료일시
     * @param pattern DateFormat 패턴
     * @return 두 일시의 시간차 (단위: 시간)
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static long differenceHours(String fromDate, String toDate, String pattern) throws ParseException {
        return differenceSeconds(fromDate, toDate, pattern) / 60 / 60;
    }

    /**
     * 주어진 두 일시 간의 시간차(단위: 일)를 가져온다.
     *
     * <pre>
     * DateUtil.differenceDays(&quot;20140301090035&quot;, &quot;20140201000000&quot;, "yyyyMMddHHmmss") = 28 // 일
     * </pre>
     *
     * @param fromDate 시작일시
     * @param toDate 종료일시
     * @param pattern DateFormat 패턴
     * @return 두 일시의 시간차 (단위: 일)
     * @throws ParseException 유효한 일시, 패턴이 아닌 경우
     */
    public static long differenceDays(String fromDate, String toDate, String pattern) throws ParseException {
        return differenceSeconds(fromDate, toDate, pattern) / 60 / 60 / 24;
    }

    /**
     * 오늘일자를 yyyyMMdd형 문자열로 가져온다.
     *
     * <pre>
     * DateUtil.getNowDate() = &quot;오늘일자(yyyyMMdd)&quot;
     * </pre>
     *
     * @return 오늘일자 (yyyyMMdd형 문자열)
     */
    public static final String getNowDate() {
        return format(new Date(), "yyyyMMdd");
    }

    /**
     * 현재일시를 yyyyMMddHHmmss형 문자열로 가져온다.
     *
     * <pre>
     * DateUtil.getNowDateTime() = &quot;현재일시(yyyyMMddHHmmss)&quot;
     * </pre>
     *
     * @return 현재일시 (yyyyMMddHHmmss형 문자열)
     */
    public static final String getNowDateTime() {
        return format(new Date(), "yyyyMMddHHmmss");
    }

    /**
     * 현재일시를 주어진 패턴의 문자열로 가져온다.
     *
     * <pre>
     * DateUtil.getNowDateTime("yyyyMMdd")                = "오늘일자(yyyyMMdd)"
     * DateUtil.getNowDateTime("yyyy-MM-dd HH:mm:ss.SSS") = "현재일시(yyyy-MM-dd HH:mm:ss.SSS)"
     * </pre>
     *
     * @param pattern DateFormat 패턴
     * @return 현재일시
     */
    public static final String getNowDateTime(String pattern) {
        return format(new Date(), pattern);
    }

    /**
     * 현재일시를 yyyyMMddHHmmssSSS형 문자열로 가져온다
     *
     * <pre>
     * DateUtil.getNowMillisDateTime() = &quot;현재일시(yyyyMMddHHmmssSSS)&quot;
     * </pre>
     *
     * @return 현재일시 (yyyyMMddHHmmssSSS형 문자열)
     */
    public static final String getNowMillisDateTime() {
        return DateFormatUtils.format(new Date(), "yyyyMMddHHmmssSSS");
    }

    /**
     * 주어진 일시 문자열의 요일을 얻는다.
     *
     * <pre>
     * DateUtil.getDayOfWeek(&quot;20140301&quot;, "yyyyMMdd") = 7 // 토요일
     * </pre>
     *
     * @param dateString 일시 문자열
     * @param pattern DateFormat 패턴
     * @return 요일 (Calendar.SUNDAY=1, Calendar.MONDAY=2, ..., Calendar.SATURDAY=7)
     * @throws ParseException
     */
    public static int getDayOfWeek(String dateString, String pattern) throws ParseException {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(toDate(dateString, pattern));
        return calendar.get(Calendar.DAY_OF_WEEK);
    }

    /**
     * 주어진 일시 문자열에 해당하는 주에서 원하는 요일의 날짜를 얻는다. 한 주는 일요일(Calendar.SUNDAY=1)로 시작해서 토요일(Calendar.SATURDAY=7)로 끝난다.
     *
     * <pre>
     * // 20140301은 토요일
     * DateUtil.getDayOfThisWeek("20140301", "yyyyMMdd", Calendar.MONDAY) = 20140224  // 월요일
     * DateUtil.getDayOfThisWeek("20140301", "yyyyMMdd", 6)               = 20140228  // 금요일
     * </pre>
     *
     * @param dateString 일시 문자열
     * @param pattern DateFormat 패턴
     * @param dayOfWeek 요일(Calendar.SUNDAY=1, Calendar.MONDAY=2, ..., Calendar.SATURDAY=7)
     * @return 요일의 날짜
     * @throws ParseException
     */
    public static String getDayOfThisWeek(String dateString, String pattern, int dayOfWeek) throws ParseException {
        int theDay = getDayOfWeek(dateString, pattern);
        return addDays(dateString, dayOfWeek - theDay, pattern);
    }

    /**
     * 주어진 일시에 해당하는 월의 마지막 날짜를 얻는다.
     *
     * @param theDate 일시
     * @return 월의 마지막 날짜
     */
    public static int getDayOfMonth(Date theDate) {
        Calendar cal = toCalendar(theDate);
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    /**
     * 주어진 일시 문자열에 해당하는 월의 마지막 날짜를 얻는다.
     *
     * @param dateString 일시 문자열
     * @param pattern DateFormat 패턴
     * @return 월의 마지막 날짜
     * @throws ParseException
     */
    public static int getDayOfMonth(String dateString, String pattern) throws ParseException {
        return getDayOfMonth(toDate(dateString, pattern));
    }

    /**
     * 주어진 기준일시가 시작일시와 종료일시 사이에 존재하는 일시인지를 알아낸다.
     *
     * <pre>
     * DateUtil.exists("20140301090035", "20140301000000", "20140301235959") = true
     * DateUtil.exists("20140302090035", "20140301000000", "20140301235959") = false
     * </pre>
     *
     * @param theDateTime 기준일시 (yyyyMMddHHmmss)
     * @param fromDateTime 시작일시 (yyyyMMddHHmmss)
     * @param toDateTime 종료일시 (yyyyMMddHHmmss)
     * @return 시작일시와 종료일시 사이에 존재하는 일시면 true, 아니면 false
     */
//    public static boolean exists(String theDateTime, String fromDateTime, String toDateTime) {
//        return (StringUtil.isLessThan(theDateTime, fromDateTime) || StringUtil.isGreaterThan(theDateTime, toDateTime)) ? false : true;
//    }

    /**
     * 주어진 일시의 MIME(SMPT Date Header) 포맷의 일시 문자열을 얻는다.<br>
     * MIME(SMPT Date Header) 포맷은 US 로케일의 "EEE, dd MMM yyyy HH:mm:ss Z" 포맷이 사용된다.
     *
     * <pre>
     * Date theDate = DateUtil.toDate("20140301090035", "yyyyMMddHHmmss");
     * DateUtil.getMimeDateTime(theDate) = "Sat, 01 Mar 2014 09:00:35 +0900"
     * </pre>
     *
     * @param theDate 일시
     * @return MIME(SMPT Date Header) 포맷으로 변환된 일시 문자열
     */
    public static String getMimeDateTime(Date theDate) {
        return FastDateFormat.getInstance(PATTERN_SMTP_DATETIME, Locale.US).format(theDate);
    }

    /**
     * 현재일시의 MIME(SMPT Date Header) 포맷의 일시 문자열을 얻는다.<br>
     * MIME(SMPT Date Header) 포맷은 US 로케일의 "EEE, dd MMM yyyy HH:mm:ss Z" 포맷이 사용된다.
     *
     * @return 현재일시의 MIME(SMPT Date Header) 포맷으로 변환된 일시 문자열
     */
    public static String getNowMimeDateTime() {
        return FastDateFormat.getInstance(PATTERN_SMTP_DATETIME, Locale.US).format(new Date());
    }

    /**
     * 주어진 MIME(SMPT Date Header) 포맷의 일시 문자열을 Date 객체로 변환한다.<br>
     * MIME(SMPT Date Header) 포맷은 US 로케일의 "EEE, dd MMM yyyy HH:mm:ss Z" 포맷이 사용된다.
     *
     * <pre>
     * Date theDate = DateUtil.toMimeDate("Sat, 01 Mar 2014 09:00:35 +0900");
     * DateUtil.format(theDate, "yyyyMMddHHmmss") = "20140301090035"
     * </pre>
     *
     * @param mimeDateString  MIME(SMPT Date Header) 포맷의 일시 문자열
     * @return 변환 후 Date
     * @throws ParseException
     */
    public static Date toMimeDate(String mimeDateString) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(PATTERN_SMTP_DATETIME, Locale.US);
        return formatter.parse(mimeDateString);
    }


}
