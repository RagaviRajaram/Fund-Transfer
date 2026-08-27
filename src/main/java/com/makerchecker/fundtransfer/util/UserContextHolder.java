package com.makerchecker.fundtransfer.util;

/**
 * Thread-safe holder for current user context.
 * Stores the user ID for the current request thread.
 */
public class UserContextHolder {

    private static final ThreadLocal<String> userIdHolder = new ThreadLocal<>();

    /**
     * Set the current user ID for this thread.
     * Should be called by interceptor at the beginning of each request.
     *
     * @param userId The user ID from the X-User-Id header or default
     */
    public static void setUserId(String userId) {
        userIdHolder.set(userId);
    }

    /**
     * Get the current user ID for this thread.
     * Returns the value set by setUserId(), or null if not set.
     *
     * @return The current user ID, or null if not set
     */
    public static String getUserId() {
        return userIdHolder.get();
    }

    /**
     * Clear the user ID from this thread.
     * Should be called by interceptor at the end of each request.
     */
    public static void clear() {
        userIdHolder.remove();
    }
}
