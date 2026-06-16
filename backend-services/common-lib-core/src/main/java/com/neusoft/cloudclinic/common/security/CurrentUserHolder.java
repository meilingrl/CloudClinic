package com.neusoft.cloudclinic.common.security;

public final class CurrentUserHolder {

    private static final ThreadLocal<CurrentUserInfo> HOLDER = new ThreadLocal<>();

    private CurrentUserHolder() {}

    public static void set(CurrentUserInfo userInfo) {
        HOLDER.set(userInfo);
    }

    public static CurrentUserInfo get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
