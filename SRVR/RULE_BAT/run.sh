#!/bin/sh

#JAVA_HOME=/usr/java14
JAVA_HOME=/usr/

TC_LOG_DIR="/log/morpheus/EMS_RULE_BAT"
OOM_LOG=/log/morpheus/dump
APP_HOME=/Product/morpheus/sems/batch/81_lmemdbs01

SERVER_NAME=EMSDataConvertor

COMMON_LIB=$APP_HOME/lib

APP_PID=$APP_HOME/$SERVER_NAME.pid

TC_SID=EMS_RULE_BAT

CLASSPATH=$COMMON_LIB/freemarker20.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/mysql-connector-java-3.1.8-bin.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/jtds-1.2.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/classes9i.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/xerces.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/pluto.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/mercury.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/venus.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/jupiter.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/moon.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/mars.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/sms.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/rhea.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/returnmail.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/regexp.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/markab.jar
#CLASSPATH=$CLASSPATH:$COMMON_LIB/modules.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/90_module
#CLASSPATH=$CLASSPATH:$COMMON_LIB/NetComponents-1.3.8.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/commons-net-1.4.1.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/resend.jar
CLASSPATH=$CLASSPATH:$COMMON_LIB/jsch-0.1.55.jar

EXEC_CLASS=pluto.init.Activator

EXEC_CONF=$APP_HOME/conf/pluto_convert_conf.xml

HIP_MEMORY=128m

#--------------------------------------------------------------------------
# monitoring
#--------------------------------------------------------------------------
# scouter
SID=$TC_SID
#export SCT_HOME=$MORPHEUS_HOME/scouter
#export SCT_LOG=$URACLE_LOG/scouter
#echo "SID     =[$SID]"
#echo "SCT_HOME=[$SCT_HOME]"
#echo "SCT_LOG =[$SCT_LOG]"

SCOUTER_OPTS="-javaagent:$SCT_HOME/agent.java/scouter.agent.jar"
SCOUTER_OPTS="${SCOUTER_OPTS} -Dobj_name=$SID"
#SCOUTER_OPTS="${SCOUTER_OPTS} -Dscouter.config=${SCT_HOME}/agent.java/conf/$SID.conf"

dateTime=$(date +"%Y%m%d_%H%M%S")

GC_OPTS="-verbose:gc -XX:+PrintGCDetails  -XX:+PrintTenuringDistribution  -XX:+PrintGCTimeStamps  -XX:+PrintGCDateStamps"
GC_OPTS="${GC_OPTS}  -XX:+UseGCLogFileRotation  -XX:NumberOfGCLogFiles=5  -XX:GCLogFileSize=50m"
GC_OPTS="${GC_OPTS}  -Xloggc:$TC_LOG_DIR/gc/${SID}-gc_$dateTime.log"

HEAP_OPTS="-XX:MaxMetaspaceSize=512m -XX:MetaspaceSize=256m "
HEAP_OPTS="${HEAP_OPTS}  -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=$OOM_LOG  -XX:+PrintConcurrentLocks  -XX:+PrintClassHistogram "


case "$1" in

	start)
export LANG=ko_KR.euckr
export NLS_LANG=KOREAN_KOREA.KO16KSC5601
		if test -s "$APP_PID"
		then
			echo "Already $SERVER_NAME Running !" 
		else
			echo -n "Starting $SERVER_NAME Agent :"
			echo
			nohup $JAVA_HOME/bin/java $GC_OPTS $HEAP_OPTS $SCOUTER_OPTS -D$SERVER_NAME  -Dsid=$TC_SID  -Xmx$HIP_MEMORY -classpath $CLASSPATH $EXEC_CLASS $EXEC_CONF > /dev/null 2>&1 &
			echo $! > $APP_PID
			echo
		fi
export LANG=ko_KR.utf8
export NLS_LANG=KOREAN_KOREA.AL32UTF8
		;;
		
	print)
		echo -n "Create $SERVER_NAME Running Script"
		echo
		echo $JAVA_HOME/bin/java -D$SERVER_NAME -Xmx$HIP_MEMORY -classpath $CLASSPATH $EXEC_CLASS $EXEC_CONF > $SERVER_NAME.sh
		chmod +x $SERVER_NAME.sh
		echo
	;;

	run)
export LANG=ko_KR.euckr
export NLS_LANG=KOREAN_KOREA.KO16KSC5601
		echo -n "Start $SERVER_NAME Foreground"
		echo
		nohup $JAVA_HOME/bin/java -D$SERVER_NAME -Xmx$HIP_MEMORY -classpath $CLASSPATH $EXEC_CLASS $EXEC_CONF
export LANG=ko_KR.utf8
export NLS_LANG=KOREAN_KOREA.AL32UTF8
	;;

	stop)
		if test -s "$APP_PID"
		then
			SERVER_PID=`cat $APP_PID`
			echo "Killing $SERVER_NAME Agent : "
			echo
			kill $SERVER_PID
			rm -f $APP_PID
		else
			echo "No pid file found !" 
		fi
		echo
	;;
	restart)
		$0 stop
		$0 start
	;;
	*)
		echo "Usage: $0 {start|stop|restart}"
		exit 1
esac

exit 0

