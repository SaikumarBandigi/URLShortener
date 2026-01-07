package com.sb.URLShortener.service;


public class SnowflakeIdGenerator {
    private final long nodeId;
    private long lastTimestamp = -1L;
    private long sequence = 0L;
    private final static long EPOCH = 1672531200000L; // Jan 1, 2023 epoch
    private final static long NODE_ID_BITS = 10L;
    private final static long SEQUENCE_BITS = 12L;
    private final static long maxNodeId = ~(-1L << NODE_ID_BITS);

    private final static long nodeIdShift = SEQUENCE_BITS;
    private final static long timestampShift = SEQUENCE_BITS + NODE_ID_BITS;
    private final static long sequenceMask = ~(-1L << SEQUENCE_BITS);

    public SnowflakeIdGenerator(long nodeId) {
        if (nodeId < 0 || nodeId > maxNodeId)
            throw new IllegalArgumentException("nodeId out of range");
        this.nodeId = nodeId;
    }

    public synchronized long nextId() {
        long ts = timestamp();
        if (ts < lastTimestamp)
            throw new IllegalStateException("Clock moved backwards");
        if (ts == lastTimestamp) {
            sequence = (sequence + 1) & sequenceMask;
            if (sequence == 0) {
                // wait till next ms
                ts = waitNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }
        lastTimestamp = ts;
        return ((ts - EPOCH) << timestampShift) | (nodeId << nodeIdShift) | sequence;
    }

    private long waitNextMillis(long lastTs) {
        long ts = timestamp();
        while (ts <= lastTs) ts = timestamp();
        return ts;
    }

    private long timestamp() {
        return System.currentTimeMillis();
    }

}
