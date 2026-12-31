package com.silentai.app;

/** Android ringer constants: silent=0, vibrate=1, normal=2. */
final class CallPolicy {
    static final long RETENTION_MS = 24L * 60 * 60 * 1000;
    static boolean eligible(boolean enabled, boolean incoming, int ringerMode) {
        return enabled && incoming && ringerMode == 0;
    }
    static boolean expired(long receivedAt, long now) {
        return receivedAt <= 0 || receivedAt > now || now - receivedAt >= RETENTION_MS;
    }
    static long expiresAt(long receivedAt) { return receivedAt + RETENTION_MS; }
}
