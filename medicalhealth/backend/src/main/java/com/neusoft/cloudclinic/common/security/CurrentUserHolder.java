package com.neusoft.cloudclinic.common.security;

public final class CurrentUserHolder {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private CurrentUserHolder() {
    }

    public static void set(CurrentUser currentUser) {
        HOLDER.set(currentUser);
    }

    public static CurrentUser get() {
        CurrentUser currentUser = HOLDER.get();
        return currentUser == null ? CurrentUser.anonymous() : currentUser;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
