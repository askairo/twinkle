package com.twinkle.common.utils;

import com.twinkle.common.enums.BusinessType;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

/**
 * 自动设置对象属性
 *
 * @author dingsheng
 * @date 2024/8/27
 */
@Slf4j
public class AutoFillUtil {

    /**
     * 自动填充对象的属性
     *
     * @param obj          需要填充的对象
     * @param businessType 业务类型（当前用到的是新增和修改）
     */
    public static void autoFill(Object obj, BusinessType businessType) {
        try {

            // 获取当前登录用户的 ID、用户名和昵称
            Long userId = SecurityUtils.getUserId();
            String username = SecurityUtils.getUsername();
            String nickName = SecurityUtils.getNickName();

            // 设置对象的属性
            if (businessType == BusinessType.UPDATE) {
                setField(obj, "updateId", userId);
                setField(obj, "updateBy", username);
                setField(obj, "updateName", nickName);
                setField(obj, "updateTime", DateUtils.getNowDate());
            } else if (businessType == BusinessType.INSERT) {
                setField(obj, "createId", userId);
                setField(obj, "createBy", username);
                setField(obj, "createName", nickName);
                setField(obj, "createTime", DateUtils.getNowDate());
            } else if (businessType == BusinessType.APPLY) {
                setField(obj, "applicantId", userId);
                setField(obj, "applicant", username);
                setField(obj, "applicantName", nickName);
                setField(obj, "applyTime", LocalDateTime.now());
                setField(obj, "applyDept", SecurityUtils.getLoginUser().getUser().getDept().getDeptName());
            } else if (businessType == BusinessType.APPROVE) {
                setField(obj, "approverId", userId);
                setField(obj, "assignee", username);
                setField(obj, "approverName", nickName);
            }

        } catch (Exception e) {
            log.error("Error setting fields", e);
        }
    }

    /**
     * 设置对象的字段值
     *
     * @param obj       对象实例
     * @param fieldName 字段名
     * @param value     字段值
     */
    public static void setField(Object obj, String fieldName, Object value)  {
        if (obj == null) {
            throw new IllegalArgumentException("Object cannot be null");
        }

        try {
            Field field = obj.getClass()
                             .getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // 如果字段不存在，则尝试获取父类的字段
            Class<?> superClass = obj.getClass()
                                     .getSuperclass();
            if (superClass != null) {
                try {
                    Field field = superClass.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    field.set(obj, value);
                } catch (NoSuchFieldException | IllegalAccessException ignored) {
                    // 重新抛出异常

                }
            }
        } catch (Exception ignored) {

        }
    }

}

