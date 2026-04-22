package controller;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * [EXTRA-3] Rate limiting — not required by SRS.
 * Blocks an IP for BLOCK_DURATION_MS after MAX_FAILURES failed login attempts
 * within WINDOW_MS. Uses in-memory storage (resets on server restart).
 */
public class LoginRateLimiter {

    private static final int MAX_FAILURES      = 5;
    private static final long WINDOW_MS        = 5  * 60 * 1000L; // 5 minutes
    private static final long BLOCK_DURATION_MS = 5  * 60 * 1000L; // 5 minutes

    private static final Map<String, int[]>  failureCount = new ConcurrentHashMap<>();
    private static final Map<String, Long>   firstFailTime = new ConcurrentHashMap<>();
    private static final Map<String, Long>   blockedUntil  = new ConcurrentHashMap<>();

    public static void recordFailure(String ip) {
        long now = System.currentTimeMillis();

        Long first = firstFailTime.get(ip);
        if (first == null || now - first > WINDOW_MS) {
            failureCount.put(ip, new int[]{1});
            firstFailTime.put(ip, now);
        } else {
            int[] count = failureCount.get(ip);
            count[0]++;
            if (count[0] >= MAX_FAILURES) {
                blockedUntil.put(ip, now + BLOCK_DURATION_MS);
            }
        }
    }

    public static boolean isBlocked(String ip) {
        Long until = blockedUntil.get(ip);
        if (until == null) return false;
        if (System.currentTimeMillis() > until) {
            reset(ip);
            return false;
        }
        return true;
    }

    public static long secondsUntilUnblocked(String ip) {
        Long until = blockedUntil.get(ip);
        if (until == null) return 0;
        long diff = until - System.currentTimeMillis();
        return diff > 0 ? diff / 1000 : 0;
    }

    public static void reset(String ip) {
        failureCount.remove(ip);
        firstFailTime.remove(ip);
        blockedUntil.remove(ip);
    }
}
