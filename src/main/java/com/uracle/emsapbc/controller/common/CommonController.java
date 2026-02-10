package com.uracle.emsapbc.controller.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.uracle.emsapbc.base.controller.BaseController;
import com.uracle.emsapbc.common.Const;


@RestController
public class CommonController extends BaseController {
    
	
    /**
	 * 범용 접근 금지 컨트롤러
	 */
    @RequestMapping(value = Const.NO_ACCESS , method={RequestMethod.GET,RequestMethod.POST} )
    public ResponseEntity<?> accessFail() {
    	
    	if (apiErrorType.equalsIgnoreCase(Const.ApiErrorType.TWOHUNDRED)) {
    		
    		return new ResponseEntity<>(getNoUseResult(),HttpStatus.OK);	
    	} else {

    		return new ResponseEntity<>(getNoUseResult(),HttpStatus.BAD_REQUEST);
    	}
    }
    
    @RequestMapping(value = Const.NO_API , method={RequestMethod.GET,RequestMethod.POST} )
    public ResponseEntity<?> noApi() {
    	
    	if (apiErrorType.equalsIgnoreCase(Const.ApiErrorType.TWOHUNDRED)) {
    		
    		return new ResponseEntity<>(getNoDefResult(),HttpStatus.OK);	
    	} else {

    		return new ResponseEntity<>(getNoDefResult(),HttpStatus.BAD_REQUEST);
    	}
    }
}
