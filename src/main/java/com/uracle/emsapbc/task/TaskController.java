package com.uracle.emsapbc.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.uracle.emsapbc.base.controller.BaseController;
import com.uracle.emsapbc.common.Const;
import com.uracle.emsapbc.service.CommonService;

import lombok.extern.slf4j.Slf4j;

//@Component
@Slf4j
public class TaskController extends BaseController {
	

	private boolean isMain = Boolean.FALSE;

    @Value("${api.server.id}")
    private String apiServerId;
    
    @Value("${api.exeMode}")
    private String apiExeMode;
    
    @Value("${no.send.useYn}")
    private String noSendUseYn;
    
    @Value("${task.remove.useYn}")
    private String removeUseYn;
    
    @Value("${dailyReport.useYn}")
    private String dailyReportUseYn;
    
    @Value("${resend.watcher.useYn}")
    private String resendWatcherUseYn;
    
    @Value("${ogg.proc.useYn}")
    private String oggProcUseYn;
    
    @Autowired
    private CommonService commonService;
    
    
    /**
     * failover용 감시
     * @throws Exception
     */
    @Scheduled(cron = "${task.watchSrvrInfo.time}", zone="Asia/Seoul")
    @Async
	private void watchSrvrInfo() throws Exception {

		if (apiExeMode.equalsIgnoreCase(Const.ApiExeMode.API)) {
			return;
		}
		log.trace("failOver 감시 시작 isMain : " + isMain);
		
		this.isMain = commonService.isMain();
		
		log.trace("failOver 감시 종료");
	}

    
    /**
     * 재발송용 감시 배치
     * @throws Exception
     */
    @Scheduled(cron = "${task.resend.watcher}", zone="Asia/Seoul")
    @Async
	private void resendWatcher() throws Exception {
		
		if (!this.isMain) {return;}
		
		if (resendWatcherUseYn.equalsIgnoreCase(Const.YN.NO)) {return;} 
		
		log.trace("재발송 watcher start : " + isMain);
		
		try {
	
			commonService.resendWatcher();
		} catch (Exception e) {
			
			log.error(e.getMessage());
		}
		
		log.trace("재발송 watcher  end : " + isMain);
	}        
    
    
    
    /**
     * OGG 결과 전송 배치
     * @throws Exception
     */
    @Scheduled(cron = "${task.ogg.proc}", zone="Asia/Seoul")
    @Async
	private void oggProc() throws Exception {
		
		if (!this.isMain) {return;}
		
		if (oggProcUseYn.equalsIgnoreCase(Const.YN.NO)) {return;}
		
		log.trace("ogg결과전송 processor start : " + isMain);
		
		try {
			commonService.oggProcessor();
		} catch (Exception e) {
			
			log.error(e.getMessage());
		}
		
		log.trace("ogg결과전송 processor end : " + isMain);
	}
    
    /**
     * 30분간 발송지연 배치
     * @throws Exception
     */
    @Scheduled(cron = "${task.30min.nosend}", zone="Asia/Seoul")
    @Async
	private void nosendWatcher() throws Exception {
		
		if (!this.isMain) {return;}
		
		if (noSendUseYn.equalsIgnoreCase(Const.YN.NO)) {return;}
		
		log.trace("30분간 발송지연 watcher start : " + isMain);
		
		try {
			commonService.delaySend();
		} catch (Exception e) {
			
			log.error(e.getMessage());
		}
		
		log.trace("30분간 발송지연 watcher end : " + isMain);
	}
    
    /**
     * 개인정보 파기
     * @throws Exception
     */
    @Scheduled(cron = "${task.data.remover}", zone="Asia/Seoul")
    @Async
	private void dataRemover() throws Exception {
		
		if (!this.isMain) {return;}
		
		if (removeUseYn.equalsIgnoreCase(Const.YN.NO)) {return;}
		
		log.trace("개인정보 파기 start : " + isMain);
		
		try {

			commonService.dataPartRemover();
			commonService.dataTblRemover();
			
		} catch (Exception e) {
			
			log.error(e.getMessage());
		}
		
		log.trace("개인정보 파기 end : " + isMain);
	} 
    
    /**
     * 발송결과 일일 보고
     * @throws Exception
     */
    @Scheduled(cron = "${task.daily.report}", zone="Asia/Seoul")
    @Async
	private void dailyReport() throws Exception {
		
		if (!this.isMain) {return;}
		
		if (dailyReportUseYn.equalsIgnoreCase(Const.YN.NO)) {return;}
		
		log.trace("발송결과 보고 start : " + isMain);
		
		try {

			commonService.dailyReport();
			
		} catch (Exception e) {
			
			log.error(e.getMessage());
		}
		
		log.trace("발송결과 보고 end : " + isMain);
	} 
    
}
