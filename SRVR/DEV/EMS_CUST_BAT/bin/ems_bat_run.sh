#!/bin/bash

TC_PREFIX="/Product/morpheus/sems/batch/EMS_CUST_BAT"
TC_CONF_DIR="$TC_PREFIX/conf"
TC_LOG_DIR="/log/morpheus/EMS_CUST_BAT"
TC_TARGET_DIR="$TC_PREFIX/jar"
OOM_LOG=/log/morpheus/dump

TC_SID=EMS_CUST_BAT

TC_WAR="LTM_EMS_API-1.0.war"

TC_APP_CONF_FILE="$TC_CONF_DIR/application.properties"
TC_LOG_CONF_FILE="$TC_CONF_DIR/logback-spring.xml"

COMMON_LIB=$TC_PREFIX/lib

CLASSPATH=""
#CLASSPATH=$COMMON_LIB/emsProps.jar
#CLASSPATH=$CLASSPATH:$COMMON_LIB/emsCustkey.jar
#CLASSPATH=$CLASSPATH:$COMMON_LIB/emsCrypto.jar

JAVA_OPTS="-server"
JAVA_OPTS="$JAVA_OPTS -Xms2048m -Xmx2048m"
JAVA_OPTS="$JAVA_OPTS -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=$TC_LOG_DIR -Dsid=$TC_SID"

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

dateTime=$(date +"%Y%m%d_%H%M%S")

GC_OPTS="-verbose:gc -XX:+PrintGCDetails  -XX:+PrintTenuringDistribution  -XX:+PrintGCTimeStamps  -XX:+PrintGCDateStamps"
GC_OPTS="${GC_OPTS}  -XX:+UseGCLogFileRotation  -XX:NumberOfGCLogFiles=5  -XX:GCLogFileSize=50m"
GC_OPTS="${GC_OPTS}  -Xloggc:$TC_LOG_DIR/gc/${SID}-gc_$dateTime.log"

HEAP_OPTS="-XX:MaxMetaspaceSize=512m -XX:MetaspaceSize=256m "
HEAP_OPTS="${HEAP_OPTS}  -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=$OOM_LOG  -XX:+PrintConcurrentLocks  -XX:+PrintClassHistogram "


SCOUTER_OPTS="-javaagent:$SCT_HOME/agent.java/scouter.agent.jar"
SCOUTER_OPTS="${SCOUTER_OPTS} -Dobj_name=$SID"
#SCOUTER_OPTS="${SCOUTER_OPTS} -Dscouter.config=${SCT_HOME}/agent.java/conf/$SID.conf"
JAVA_OPTS="$JAVA_OPTS $SCOUTER_OPTS $GC_OPTS $HEAP_OPTS"

#echo $JAVA_OPTS

nohup java $JAVA_OPTS -Dfile.encoding=UTF-8\
	-DLOG_HOME=$TC_LOG_DIR\
	-Dlogging.config="$TC_LOG_CONF_FILE"\
	-Dspring.config.location="$TC_APP_CONF_FILE"\
	-Demsapbc.home="$TC_PREFIX"\
	-jar $TC_TARGET_DIR/$TC_WAR  1> /dev/null 2>&1 &
exit 0