package com.mcp_caldav.config;

public class JwtContextHolder {

    private static final ThreadLocal<JwtContext> contextHolder = new ThreadLocal<>();

    public static void setContext(JwtContext context) {
        contextHolder.set(context);
    }

    public static JwtContext getContext() {
        return contextHolder.get();
    }

    public static void clear() {
        contextHolder.remove();
    }

    public static String getEmail() {
        JwtContext ctx = contextHolder.get();
        return ctx != null ? ctx.email() : "";
    }

    public static String getToken() {
        JwtContext ctx = contextHolder.get();
        return ctx != null ? ctx.token() : "";
    }

    public record JwtContext(String email, String token) {}
}
