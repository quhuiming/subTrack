package com.subtrack.common.security;

import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;

public final class UserContext {
    private static final ThreadLocal<CurrentUser> CURRENT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        CURRENT.set(user);
    }

    public static CurrentUser getRequired() {
        CurrentUser user = CURRENT.get();
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Login required");
        }
        return user;
    }

    public static Long userId() {
        return getRequired().id();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
