package com.uracle.emsapbc.common;

public class Const {

	public static final String BLANK = "";
	
	public static final String CR = "\r\n";
	
	public static final String SRVRINFO_KRY = "M";
	
    public class YN {
    	public static final String YES = "Y";
    	public static final String NO = "N";
    }    
	
    public static final String NO_DATA = "해당되는 데이터가 없습니다.";
    
    public class URI {
    	// Token 획득용
    	public static final String GET_AUTH_TOKEN = "getAuthToken.ums";
    	// Token 삭제용
    	public static final String DELETE_AUTH_TOKEN = "deleteAuthToken.ums";

    	// RestFul API용 발송이력 조회
    	public static final String SEND_HISTORY = "sendHistory.ums";
    	
    	//캠페인 솔루션 EMS 서식 등록
    	public static final String INS_EMS_TEMPLATE = "insEmsTemplate.ums";
    	
    	//캠페인 솔루션 EMS 서식 목록 조회용
    	public static final String GET_EMS_TEMPLATE_LIST = "getEmsTemplateList.ums";
    	//캠페인 솔루션 EMS 서식 상세보기 조회용
    	public static final String GET_EMS_TEMPLATE_DETAIL = "getEmsTemplateDetail.ums";
    	
    	// 메일 발송용
    	public static final String SEND_MAIL = "sendMail.ums";
    	
    	// 수신거부 등록
    	public static final String RECEIVE_YN = "receiveYn.ums";
    }
    
    
    public class TOKEN_ERROR {

    	// Key 유효일이 지났습니다.
    	public static final String EXPIRED_TRANSKEY = "101";
    	// 헤더에 토큰이 포함되어 있지 않습니다.
    	public static final String NO_TOKEN_INHEADER = "102";
    	// TOKEN정보가 유효 하지 않습니다.
    	public static final String INVALID_TOKEN = "103";
    	// TOKEN 유효일이 지났습니다.
    	public static final String EXPIRED_TOKEN = "104";    	
    	// 해당되는 데이터가 없습니다.
    	public static final String NO_DATA = "105";    	
    	// 헤더의 TOKEN정보가 유효 하지 않습니다.
    	public static final String INVALID_TOKEN_INHEADER = "106";
    }
    
    public class EMS_TEMPLATE_ERROR {
    	//유효한 파라미터가 포함되어 있지 않습니다.
    	public static final String NO_VALID_PARAMETER = "301";
    	//파라미터에 접근할 수 있는 권한이 없습니다.
    	public static final String CANNOT_ACCESS_FIELD = "302";
    	//잘못된 타입의 파라미터입니다.
    	public static final String ILLEGAL_ARGUMENT = "303";
    	//STARTCNT 값이 유효하지 않습니다.
    	public static final String INVALID_PARAMETER_STARTCNT = "304";
    	// 해당되는 데이터가 없습니다.
    	public static final String NO_DATA = "305";
    	// 서식등록 처리에 오류가 발생했습니다
    	public static final String TRAN_EXCEPTION = "399";   
    }
    
    public class SEND_HISTORY {
    	
    	// 검색조건을 입력하여주세요.
    	public static final String ALL_NOTHING = "401";
    	
    	// 검색Type을 입력하여주세요.
    	public static final String STYPE_NULL = "402";    	
    	
    	// 검색기간을 정확히입력하여주세요.
    	public static final String SPERIOD_NULL = "403";    	
    	
    	// 검색기간의 포맷이 잘못되었습니다. 포맷 : yyyyMMdd
    	public static final String SPERIOD_FORMAT = "404";    
    }
    
    public class REAL_SENDMAIL {
    	
    	// 필수입력값을 입력하여주세요.
    	public static final String NO_REQ = "601";
    	public static final String NO_REQ_STAT = "는 필수 입력값입니다.";
    	
    	// 이메일이 형식에 맞지 않습니다.
    	public static final String NO_EMAIL = "602";    	
    	
    	// 이메일이 형식에 맞지 않습니다.
    	public static final String DUP_BIZKEY = "603";    
    	public static final String DUP_BIZKEY_STAT = "가 이미 등록되어 있습니다.";
    }
    
    public class RESEND_WATCHER_TBL {
    	
    	public static final String RESEND_DELIMITER = "\\|";
    	
    	public static final String EDM_NEW_LIST 		= "EDM_NEW_LIST";
    	public static final String EMS_TB_AUTO_LOD_LIST = "EMS_TB_AUTO_LOD_LIST";
    	public static final String EMS_TB_BIG_DATA 		= "EMS_TB_BIG_DATA";
    	public static final String EMS_TB_DEEPLINK 		= "EMS_TB_DEEPLINK";
    	public static final String EMS_TB_ERMS_LIST 	= "EMS_TB_ERMS_LIST";
    	public static final String EMS_TB_FDS 			= "EMS_TB_FDS";
    	public static final String EMS_TB_HM_PW 		= "EMS_TB_HM_PW";
    	public static final String EMS_TB_LMIS_CNFM_LIST = "EMS_TB_LMIS_CNFM_LIST";
    	public static final String EMS_TB_LMMS 			= "EMS_TB_LMMS";
    	public static final String EMS_TB_LPOINT 		= "EMS_TB_LPOINT";
    	public static final String EMS_TB_ONERS 		= "EMS_TB_ONERS";
    	public static final String EMS_TB_OP_LIST 		= "EMS_TB_OP_LIST";
    	public static final String EMS_TB_OW_ADJ_IZ 	= "EMS_TB_OW_ADJ_IZ";
    	public static final String EMS_TB_RSCH_PLAT_DMCY_LIST = "EMS_TB_RSCH_PLAT_DMCY_LIST";
    	public static final String EMS_TB_RSCH_PLAT_LIST = "EMS_TB_RSCH_PLAT_LIST";
    	public static final String REAL_SEGMENT_DATA 	= "REAL_SEGMENT_DATA";
    	public static final String EMS_TB_OW_ADJ_UNIT_ADJ_IZ = "EMS_TB_OW_ADJ_UNIT_ADJ_IZ";
    	public static final String EMS_TB_OW_COP_MC_ADJ_IZ = "EMS_TB_OW_COP_MC_ADJ_IZ";
    	public static final String EMS_TB_OW_VANCO_ADJ_IZ 	= "EMS_TB_OW_VANCO_ADJ_IZ";
    	
    }
    

    public static final String API_ERROR_DELIMITER = "~";
    
    public class ACCESS_METHOD {
    	public static final String POST = "POST";
    	public static final String GET = "GET";
    }
    
    public static final String TOKEN = "token";
    
    // Interceptor가 controller에 보내는 메세지
    public static final String AIM = "AIM";

    /** 대상자 Result ID 값 **/
    public static final String RESULT_ID_PREFIX = "data";
    /** 공백 **/
	public static final String SPACE = " ";
	/** Log Id **/
	public static final String LOG_ID = "logId";
	/** Dummy*/
	public static final String DUMMY = "DUMMY";

	/**
     * 메일 타입.
     */
    public class MailType{
        /** 보안메일: SMAIL */
        public static final String SECUMAIL = "SMAIL";
        /** HTML TO PDF : HTMLPDF */
        public static final String HTML2PDF = "HTMLPDF";
        /** 사용안함 : NONE */
        public static final String NONE = "NONE";
    }

    public class Flag {
    	/** 전송대기(SEND_FG) */
        public static final String READY = "R";
    }

    public class ResultCode {
    	/** 필수 변수값 없음 */
	    public static final String MENDATORY_FAIL = "100";
    	/** 성공 */
	    public static final String SUCCESS = "000";
	    /** 실패 */
	    public static final String FAIL = "500";
    }

    /** # API 사용 모드
     * A : API , B : Batch
	* */
    public class ApiExeMode{
        /** Api Mode */
        public static final String API = "A";
        /** Batch Mode */
        public static final String BATCH = "B";
    }

    /**
     * Log사용 여부
     * apiLog 타입 A : all L : logOnly E : exceptionOnly
     */
    public class ApiLogType {
    	public static final String ALL = "A";  // ALL
    	public static final String LOG = "L";  // LOG Only
    	public static final String EXCEPTION = "E";  // Exception Only
    	public static final String NONE = "N";  // None
    }

    /**
     * 처리 상태
     *
     */
    public class SuccessInfo {
    	public static final String NORMAL = "N";
    	public static final String ERROR  = "E";
    }
    /**
     * api 처리상태 (시작 : B, 처리중 : I, 종료 : F)
     */
    public class ApiStatus {
    	public static final String BEGIN = "B";   // 시작
    	public static final String ING = "I";     // 처리중
    	public static final String FINISH = "F";  // 종료
    }


    /**
     * API 에러시 정상 Http code로 출력할지 에러 code로 출력할지 판단 flag
     * # 정상 출력 : E(Http : 200) 에러코드 출력 : O (Http : 500)
     */
    public class ApiErrorType {
    	public static final String TWOHUNDRED = "E";
    	public static final String FIVEHUNDRED = "O";
    }

    public class BatchRequestErrCode {
    	public static final String OK = "0";
    	public static final String SAM_FILE_VALIDATION_ERROR = "1";
    }

    public class OutBoundResponseCode {
    	public static final String OK = "OK";
    	public static final String FAIL = "FAIL";
    }

    public enum Code {
    	DAY("DAY","1"),
    	WEEK("WEEK","2"),
    	MONTH("MONTH","3"),
    	ONCE("ONCE","4");
    	private String key;
        private String name;

        Code(String key, String name) {
            this.key = key;
            this.name = name;
        }
        public String getKey() {
            return key;
        }

        public String getName() {
            return name;
        }
        public static String find(String code){
            for(Code e : Code.values()){
              if(code.equalsIgnoreCase(e.getKey())) {
                  return e.getName();
              }
            }
            return null;
        }
    }

    /**
     *  Access 거부 Uri
     */
    public static final String NO_ACCESS = "/noAccess";

    /**
     * API가 없는 Uri
     */
    public static final String NO_API = "/noApi";

    /**
     * Error Uri
     */
    public static final String ERROR_API = "/error";
	
	

}
