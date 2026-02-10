@echo off
setlocal enabledelayedexpansion

:: 1. 경로 설정 (사용자 환경에 맞게 수정하세요)
set "TC_PREFIX=D:\ems\EMS_CUST_BAT"
set "TC_CONF_DIR=%TC_PREFIX%\conf"
set "TC_LOG_DIR=D:\log\morpheus\EMS_CUST_BAT"
set "TC_TARGET_DIR=%TC_PREFIX%\jar"
set "OOM_LOG=D:\log\morpheus\dump"

set "TC_SID=EMS_CUST_BAT"
set "TC_WAR=LTM_EMS_API-1.0.war"

set "TC_APP_CONF_FILE=%TC_CONF_DIR%\application.properties"
set "TC_LOG_CONF_FILE=%TC_CONF_DIR%\logback-spring.xml"

:: 2. 로그 폴더가 없으면 생성
if not exist "%TC_LOG_DIR%\gc" mkdir "%TC_LOG_DIR%\gc"
if not exist "%OOM_LOG%" mkdir "%OOM_LOG%"

:: 3. 자바 옵션 설정
set "JAVA_OPTS=-server -Xms2048m -Xmx2048m"
set "JAVA_OPTS=%JAVA_OPTS% -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=%TC_LOG_DIR% -Dsid=%TC_SID%"

:: 4. 날짜 및 시간 설정 (파일명용)
set "dateTime=%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%%time:~6,2%"
set "dateTime=%dateTime: =0%"

:: 5. GC 및 Heap 옵션
set "GC_OPTS=-verbose:gc -XX:+PrintGCDetails -XX:+PrintTenuringDistribution -XX:+PrintGCTimeStamps -XX:+PrintGCDateStamps"
set "GC_OPTS=%GC_OPTS% -XX:+UseGCLogFileRotation -XX:NumberOfGCLogFiles=5 -XX:GCLogFileSize=50m"
set "GC_OPTS=%GC_OPTS% -Xloggc:%TC_LOG_DIR%\gc\%TC_SID%-gc_%dateTime%.log"

set "HEAP_OPTS=-XX:MaxMetaspaceSize=512m -XX:MetaspaceSize=256m"
set "HEAP_OPTS=%HEAP_OPTS% -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=%OOM_LOG% -XX:+PrintConcurrentLocks -XX:+PrintClassHistogram"
 
set "FINAL_OPTS=%JAVA_OPTS% %GC_OPTS% %HEAP_OPTS%"

:: 7. 실행
echo Starting %TC_SID%...
java %FINAL_OPTS% -Dfile.encoding=UTF-8 ^
    -DLOG_HOME="%TC_LOG_DIR%" ^
    -Dlogging.config="%TC_LOG_CONF_FILE%" ^
    -Dspring.config.location="%TC_APP_CONF_FILE%" ^
    -Demsapbc.home="%TC_PREFIX%" ^
    -jar "%TC_TARGET_DIR%\%TC_WAR%"

pause