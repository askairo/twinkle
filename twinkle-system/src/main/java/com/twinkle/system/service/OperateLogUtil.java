package com.twinkle.system.service;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.annotation.LogField;
import com.twinkle.common.utils.DictUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class OperateLogUtil {
    public static Map<String, Object> parse(Object obj) {
        Map<String, Object> infoMap = new HashMap<>();
        if(obj==null){
            return infoMap;
        }
        // 获取对象的类
        Class<?> clazz = obj.getClass();

        // 获取所有字段
        Field[] fields = java.util.stream.Stream.concat(
                Arrays.stream(clazz.getDeclaredFields()),
                Arrays.stream(clazz.getSuperclass().getDeclaredFields())
                                      ).toArray(Field[]::new);

        for (Field field : fields) {
            if(field.isAnnotationPresent(LogField.class)){
                fillInfoMap(obj, field, infoMap);
            }
        }

        return infoMap;
    }

    private static void fillInfoMap(Object obj, Field field, Map<String, Object> infoMap) {

        LogField annotation = field.getAnnotation(LogField.class);
        field.setAccessible(true);
        try {
            Object value = field.get(obj);
            if (annotation.isList()) {
                List<?> list = (List<?>) value;
                if (!CollectionUtils.isEmpty(list)) {
                    infoMap.put(annotation.name(), parseList(list));
                }
            } else {
                infoMap.put(annotation.name(), parseString(annotation, value));
            }
        } catch (IllegalAccessException e) {
            log.error("OperateLogUtil fillInfoMap fail:{}", e.getMessage(), e);
        }
    }

    private static Object parseString(LogField annotation, Object value) {
        if (annotation.dictType() != null && !annotation.dictType().isEmpty()) {
            if(annotation.separator() != null && !annotation.separator().isEmpty()){
                List<String> list = StrUtil.split((String) value, annotation.separator()).stream()
                                           .map(item -> DictUtils.getDictLabel(annotation.dictType(),
                                                                               String.valueOf(item)))
                                           .collect(Collectors.toList());
                return StrUtil.join(annotation.separator(), list);
            }else{
                return DictUtils.getDictLabel(annotation.dictType(),
                                                                      String.valueOf(value));
            }
        } else {
            return value;
        }
    }

    public static List<Map<String, Object>> parseList(List<?> linkmen) {
        List<Map<String, Object>> linkmanInfoList = new ArrayList<>();
        for (Object linkman : linkmen) {
            Map<String, Object> linkmanInfo = new HashMap<>();
            Class<?> clazz = linkman.getClass();
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                if (field.isAnnotationPresent(LogField.class)) {
                    LogField annotation = field.getAnnotation(LogField.class);
                    try {
                        // 设置私有字段可访问
                        field.setAccessible(true);
                        Object value = field.get(linkman);
                        /*字典字段，转成显示值*/
                        if (annotation.dictType() != null && !annotation.dictType().isEmpty()) {
                            linkmanInfo.put(annotation.name(), DictUtils.getDictLabel(annotation.dictType(),
                                    String.valueOf(value)));
                        } else {
                            linkmanInfo.put(annotation.name(), value);
                        }
                        /*唯一业务标识，添加*/
                        if (annotation.isBizId()) {
                            linkmanInfo.put(LogField.bizId, linkmanInfo.get(annotation.name()));
                            linkmanInfo.put(LogField.bizName, annotation.name());
                        }
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            }
            linkmanInfoList.add(linkmanInfo);
        }

        return linkmanInfoList;
    }

    public static String compare(Map<String, Object> before, Map<String, Object> after) {
        StringBuilder diff = new StringBuilder();
        for (String key : before.keySet()) {
            Object beforeValue = before.get(key);
            Object afterValue = after.get(key);
            if (!Objects.equals(beforeValue, afterValue)) {
                if (beforeValue instanceof List && afterValue instanceof List) {
                    // 比较 List 类型的字段
                    List<Map<String, Object>> beforeList = (List<Map<String, Object>>) beforeValue;
                    List<Map<String, Object>> afterList = (List<Map<String, Object>>) afterValue;
                    List<String> listDiff = compareLists(beforeList, afterList);
                    diff.append(StrUtil.join("、", listDiff));
                    if(diff.length()>0){
                        diff.append("、");
                    }
                } else {
                    // 比较非 List 类型的字段
                    diff.append(key).append("[").append(beforeValue).append("]->").append("[").append(afterValue).append("]、");
                }
            }
        }
        // 去掉最后一个逗号
        if (diff.length() > 0) {
            diff.deleteCharAt(diff.length() - 1);
        }

        return diff.toString();
    }

    public static List<String> compareLists(List<Map<String, Object>> before, List<Map<String, Object>> after) {
        List<String> listDiff = new ArrayList<>();

        // 新增的
        List<Map<String, Object>> adds = after.stream()
                                              .filter(afterItem -> before.stream()
                                                                         .noneMatch(beforeItem -> Objects.equals(beforeItem.get(LogField.bizId), afterItem.get(LogField.bizId))))
                                              .collect(Collectors.toList());
        adds.forEach(item -> {
            Object bizValue = item.get(LogField.bizId);
            Object bizName = item.get(LogField.bizName);
            String content = String.format("新增%s[%s]", bizName, bizValue);
            listDiff.add(content);
        });

        // 删除的
        List<Map<String, Object>> deletes = before.stream()
                                                  .filter(beforeItem -> after.stream()
                                                                             .noneMatch(afterItem -> Objects.equals(beforeItem.get(LogField.bizId), afterItem.get(LogField.bizId))))
                                                  .collect(Collectors.toList());
        deletes.forEach(item -> {
            Object bizValue = item.get(LogField.bizId);
            Object bizName = item.get(LogField.bizName);
            String content = String.format("删除%s[%s]", bizName, bizValue);
            listDiff.add(content);
        });

        // 修改的
        after.removeAll(adds);
        before.removeAll(deletes);
        after.forEach(afterItem -> {
            StringBuilder diff = new StringBuilder();
            Object bizValue = afterItem.get(LogField.bizId);
            Object bizName = afterItem.get(LogField.bizName);
            // 过滤出匹配的那一条
            Map<String, Object> beforeItem = before.stream()
                                                   .filter(item -> Objects.equals(item.get(LogField.bizId), bizValue))
                                                   .findFirst()
                                                   .get();
            for (String field : beforeItem.keySet()) {
                Object beforeValue = beforeItem.get(field);
                Object afterValue = afterItem.get(field);
                if (!Objects.equals(beforeValue, afterValue) && !LogField.bizId.equals(field)) {
                    diff.append(field).append("[").append(beforeValue).append("]->").append("[").append(afterValue).append("]、");
                }
            }
            if(diff.length()>0){
                diff.insert(0, bizName + "[" + bizValue + "]");
                diff.deleteCharAt(diff.length() - 1);
                listDiff.add(diff.toString());
            }
        });

        return listDiff;
    }

    /**
     * 从@LogField注解中提取主表ID
     * @param obj 对象实例
     * @return 主表ID
     */
    public static Long getMasterId(Object obj) {
        if (obj == null) return null;

        Class<?> clazz = obj.getClass();
        Field[] fields = java.util.stream.Stream.concat(
                Arrays.stream(clazz.getDeclaredFields()),
                Arrays.stream(clazz.getSuperclass().getDeclaredFields())
        ).toArray(Field[]::new);

        for (Field field : fields) {
            if (field.isAnnotationPresent(LogField.class)) {
                LogField annotation = field.getAnnotation(LogField.class);
                if (annotation.isMasterId()) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(obj);
                        if (value instanceof Number) {
                            return ((Number) value).longValue();
                        }
                    } catch (IllegalAccessException e) {
                        log.error("Failed to extract masterId from annotation: {}", e.getMessage());
                    }
                    break;
                }
            }
        }
        return null;
    }

}


