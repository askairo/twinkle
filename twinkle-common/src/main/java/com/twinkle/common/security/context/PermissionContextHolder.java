package com.twinkle.common.security.context;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import com.twinkle.common.core.text.Convert;

/**
 * 权限信息
 * 
 * @author twinkle
 */
public class PermissionContextHolder
{
    private static final ThreadLocal<String> CONTEXT_HOLDER = new com.alibaba.ttl.TransmittableThreadLocal<>();
    private static final String PERMISSION_CONTEXT_ATTRIBUTES = "PERMISSION_CONTEXT";

    /**
     * 设置权限上下文
     * 同时设置 TTL 和 RequestAttributes 确保同步和异步都能获取到
     */
    public static void setContext(String permission)
    {
        CONTEXT_HOLDER.set(permission);
        try {
            RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                attributes.setAttribute(PERMISSION_CONTEXT_ATTRIBUTES, permission, RequestAttributes.SCOPE_REQUEST);
            }
        } catch (Exception ignored) {
            // 忽略异常，确保不影响主流程
        }
    }

    /**
     * 获取权限上下文
     * 1. 优先从活跃的 RequestAttributes 中获取（最安全，随请求销毁）
     * 2. 若 RequestAttributes 不存在或已失效（异步场景），从 TTL 中获取
     */
    public static String getContext()
    {
        // 1. 尝试从当前请求属性获取
        try {
            RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                Object attr = attributes.getAttribute(PERMISSION_CONTEXT_ATTRIBUTES, RequestAttributes.SCOPE_REQUEST);
                if (attr != null) {
                    return Convert.toStr(attr);
                }
            }
        } catch (Exception ignored) {
            // 某些情况下 getRequestAttributes 会抛异常，执行 fallback
        }

        // 2. 兜底：从保留了副本的 TTL 中获取（处理异步/流式上传）
        return CONTEXT_HOLDER.get();
    }

    /**
     * 清理上下文，防止线程池污染
     */
    public static void clearContext()
    {
        CONTEXT_HOLDER.remove();
    }
}

