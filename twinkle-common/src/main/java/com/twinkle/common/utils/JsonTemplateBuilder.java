package com.twinkle.common.utils;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Map;

/**
 * JSON模板构建器
 */
public class JsonTemplateBuilder {

    /**
     * 根据给定的JSON模板和参数Map创建一个新的JSON对象。
     *
     * @param template   模板JSON对象。
     * @param parameters 参数Map。
     * @return 基于模板和参数创建的新JSON对象。
     */
    public static JSONObject buildFromTemplate(JSONObject template, Map<String, Object> parameters) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null.");
        }
        if (parameters == null) {
            throw new IllegalArgumentException("Parameters cannot be null.");
        }
        return deepCopyAndSetValues(template, parameters);
    }

    /**
     * 深拷贝一个JSON对象并设置参数值。
     *
     * @param original   原始JSON对象。
     * @param parameters 参数Map。
     * @return 深拷贝后的JSON对象，并设置了参数值。
     */
    private static JSONObject deepCopyAndSetValues(JSONObject original, Map<String, Object> parameters) {
        JSONObject copy = new JSONObject();
        for (String key : original.keySet()) {
            Object value = original.get(key);
            if (value instanceof JSONObject) {
                copy.set(key, deepCopyAndSetValues((JSONObject) value, parameters));
            } else if (value instanceof JSONArray) {
                copy.set(key, deepCopyAndSetValues(key, (JSONArray) value, parameters));
            } else {
                // 设置参数值
                copy.set(key, parameters.getOrDefault(key, value));
            }
        }
        return copy;
    }

    /**
     * 深拷贝一个JSONArray并设置参数值。
     *
     * @param original   原始JSONArray。
     * @param parameters 参数Map。
     * @return 深拷贝后的JSONArray，并设置了参数值。
     */
    private static JSONArray deepCopyAndSetValues(String key, JSONArray original, Map<String, Object> parameters) {
        JSONArray copy = new JSONArray();
        if (original.isEmpty()) {
            // 设置参数值
            if (parameters.containsKey(key)) {
                copy.addAll((Collection<?>) parameters.get(key));
            }
            return copy;
        }

        for (int i = 0; i < original.size(); i++) {
            Object value = original.get(i);
            if (value instanceof JSONObject) {
                copy.put(deepCopyAndSetValues((JSONObject) value, parameters));
            } else if (value instanceof JSONArray) {
                copy.put(deepCopyAndSetValues(null, (JSONArray) value, parameters));
            } else {
                // 设置参数值
                copy.put(parameters.getOrDefault(Integer.toString(i), value));
            }
        }

        return copy;
    }

    /**
     * 从文件中读取JSON内容。
     *
     * @param filePath 文件路径。
     * @return JSON对象
     */
    public static JSONObject readJsonFromFile(String filePath) {
        StringBuilder jsonString = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(Files.newInputStream(Paths.get(filePath))))) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line)
                          .append("\n");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("file failed to be read");
        }
        return new JSONObject(jsonString.toString());
    }
}

