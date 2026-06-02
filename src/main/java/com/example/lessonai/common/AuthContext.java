package com.example.lessonai.common;

/**
 * 当前请求登录用户上下文。
 *
 * <p>使用 ThreadLocal 保存当前请求的用户信息，避免在每个 Service 方法中都显式传递用户参数。
 * 请求结束后由拦截器清理，防止线程复用造成数据串用。</p>
 */
public final class AuthContext {

    private static final ThreadLocal<AuthUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    /**
     * 保存当前请求用户。
     */
    public static void set(AuthUser user) {
        HOLDER.set(user);
    }

    /**
     * 获取当前请求用户。
     */
    public static AuthUser get() {
        return HOLDER.get();
    }

    /**
     * 获取当前用户名。
     */
    public static String getUsername() {
        AuthUser user = get();
        return user == null ? null : user.getUsername();
    }

    /**
     * 清理当前线程用户信息。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
