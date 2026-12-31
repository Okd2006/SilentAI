package com.silentai.app;
public class CallPolicyTest {
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
    public static void main(String[] args) {
        check(CallPolicy.eligible(true,true,0),"incoming call in true silent mode");
        check(!CallPolicy.eligible(true,true,1),"vibrate excluded");
        check(!CallPolicy.eligible(true,true,2),"normal excluded");
        check(!CallPolicy.eligible(true,false,0),"outgoing excluded");
        check(!CallPolicy.eligible(false,true,0),"monitoring disabled excluded");
        long now=1700000000000L;
        check(!CallPolicy.expired(now-CallPolicy.RETENTION_MS+1,now),"retained one ms before 24h");
        check(CallPolicy.expired(now-CallPolicy.RETENTION_MS,now),"expired at exactly 24h");
        check(CallPolicy.expired(now-CallPolicy.RETENTION_MS-1,now),"expired after 24h");
        check(CallPolicy.expired(now+1,now),"invalid future timestamp excluded");
        check(CallPolicy.expiresAt(now)==now+86400000L,"expiry anchored to original call");
    }
}
