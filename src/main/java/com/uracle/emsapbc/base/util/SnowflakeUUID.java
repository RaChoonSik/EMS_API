package com.uracle.emsapbc.base.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class SnowflakeUUID {
    private long epoch = 1609459200000L; // 기준 타임스탬프 (2021-01-01)
//    private final long serverIdBits = 10L; // 서버 ID를 위한 비트 수(1부터 시작시 1023개의 서버 번호 저장 가능) 0 ~ 1023
    private final long serverIdBits = 6L; // 서버 ID를 위한 비트 수(1부터 시작시 1023개의 서버 번호 저장 가능) 0 ~ 63
    private final long maxServerId = (1L << serverIdBits) - 1; // 서버 ID 최대값
    private final long sequenceBits = 12L; // 시퀀스 번호를 위한 비트 수
    private final long serverIdShift = sequenceBits; // 서버 ID 이동 비트
    private final long timestampShift = sequenceBits + serverIdBits; // 타임스탬프 이동 비트
    private final long sequenceMask = (1L << sequenceBits) - 1; // 시퀀스 번호 마스크

    private long serverId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    public SnowflakeUUID() {
    	// vm argument
    	int serverId = Integer.parseInt(System.getProperty("serverId"));
    	snowflakeUUID(serverId);
    }
	public SnowflakeUUID(long serverId) {
		snowflakeUUID(serverId); 
    }
	private void snowflakeUUID(long serverId) {
		if (serverId < 0 || serverId > maxServerId) {
			throw new IllegalArgumentException(String.format("Server ID must be between 0 and %d", maxServerId));
		}
		// 기준 시간인 2024-10-01 00:00:00으로부터 시간차 계산
		LocalDateTime dateTime = LocalDateTime.of(2024, 10, 1, 0, 0, 0);
		epoch = dateTime.atZone(ZoneOffset.UTC).toInstant().toEpochMilli(); 
		
		this.serverId = serverId;
	}

    public synchronized long nextId() {
        long timestamp = System.currentTimeMillis();
        
        if (timestamp < lastTimestamp) {
            throw new RuntimeException("Clock moved backwards.");
        }

        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & sequenceMask;
            if (sequence == 0) {
                // 시퀀스 번호가 넘칠 경우 다음 밀리초까지 대기
                while (timestamp <= lastTimestamp) {
                    timestamp = System.currentTimeMillis();
                }
            }
        } else {
            sequence = 0L;
        }

        lastTimestamp = timestamp;
        return ((timestamp - epoch) << timestampShift) | (serverId << serverIdShift) | sequence;
    }
    
    private final char[] BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

    public String decimalToBase62(long decimal) {
        StringBuilder result = new StringBuilder();
        
        do {
            result.append(BASE62_CHARS[(int) (decimal % 62)]);
            decimal /= 62;
        } while (decimal > 0);

        return result.reverse().toString();
    }
    
    public String nextIdToShort() {
    	return decimalToBase62(nextId());
    }
    
	public static void main(String[] args) {
		System.out.printf("Integer.BYTES: %d, Integer.MAX_VALUE: %d\n", Integer.BYTES, Integer.MAX_VALUE);
		System.out.printf("Long.BYTES: %d, Long.MAX_VALUE: %d\n", Long.BYTES, Long.MAX_VALUE);
		
		SnowflakeUUID suuid = null;
//		SnowflakeUUID suuid = new SnowflakeUUID(1);
//		System.out.println(suuid.nextId());
//		String str = suuid.nextIdToShort();
//		System.out.println(str + ", length=" + str.length());
		for(int i = 1; i <= 50; i++) {
			suuid = new SnowflakeUUID(i);
			System.out.printf("[%3d] id: %d, short: %s, length: %d\n", i, suuid.nextId(), suuid.nextIdToShort(), suuid.nextIdToShort().length());
		}
	}
}
