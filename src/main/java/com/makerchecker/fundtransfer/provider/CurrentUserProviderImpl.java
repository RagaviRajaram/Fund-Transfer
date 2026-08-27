package com.makerchecker.fundtransfer.provider;

import com.makerchecker.fundtransfer.util.UserContextHolder;
import com.yourcompany.rbac.spi.CurrentUserProvider;
import org.springframework.stereotype.Component;

/**
 * Implementation of CurrentUserProvider using ThreadLocal user context.
 * 
 * The user ID is set by CurrentUserInterceptor from the X-User-Id header.
 * If not provided in header, defaults to "1".
 */
@Component
public class CurrentUserProviderImpl implements CurrentUserProvider {

    @Override
    public String getCurrentUserId() {
        String userId = UserContextHolder.getUserId();
        // Fallback to "1" if user context is not set
        // This handles cases where requests bypass the interceptor
        return userId != null ? userId : "1";
    }
}

