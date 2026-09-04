package com.rental.common.security;

import com.rental.common.exception.BusinessException;
import com.rental.common.api.ResultCode;

public final class SecurityContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        LoginUser user = HOLDER.get();
        if (user == null) throw new BusinessException(ResultCode.UNAUTHORIZED);
        return user;
    }

    public static Long currentUserId() {
        return get().getUserId();
    }

    public static String currentUsername() {
        return get().getUsername();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
