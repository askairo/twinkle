package com.twinkle.common.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class StringSimilarityUtil {
    // 地址缩写映射
    private static final Map<String, String> ABBREVIATIONS = new HashMap<>();

    static {
        // 街道类型缩写
        ABBREVIATIONS.put("drive", "dr");
        ABBREVIATIONS.put("dr", "drive");
        ABBREVIATIONS.put("street", "st");
        ABBREVIATIONS.put("st", "street");
        ABBREVIATIONS.put("avenue", "ave");
        ABBREVIATIONS.put("ave", "avenue");
        ABBREVIATIONS.put("boulevard", "blvd");
        ABBREVIATIONS.put("blvd", "boulevard");
        ABBREVIATIONS.put("road", "rd");
        ABBREVIATIONS.put("rd", "road");
        ABBREVIATIONS.put("lane", "ln");
        ABBREVIATIONS.put("ln", "lane");
        ABBREVIATIONS.put("court", "ct");
        ABBREVIATIONS.put("ct", "court");
        ABBREVIATIONS.put("apartment", "apt");
        ABBREVIATIONS.put("apt", "apartment");
        ABBREVIATIONS.put("suite", "ste");
        ABBREVIATIONS.put("ste", "suite");

        // 数字替换模式
        ABBREVIATIONS.put("first", "1st");
        ABBREVIATIONS.put("second", "2nd");
        ABBREVIATIONS.put("third", "3rd");
        ABBREVIATIONS.put("fourth", "4th");
    }

    /**
     * 地址标准化处理
     */
    private static String normalizeAddress(String address) {
        if (address == null) return "";

        String normalized = address.toLowerCase().trim();

        // 移除特殊符号
        normalized = normalized.replaceAll("[^a-z0-9\\s]", " ");

        // 标准化空白字符
        normalized = normalized.replaceAll("\\s+", " ").trim();

        // 标准化缩写
        String[] words = normalized.split("\\s+");
        List<String> normalizedWords = new ArrayList<>();

        for (String word : words) {
            // 检查缩写映射
            String mapped = ABBREVIATIONS.getOrDefault(word, word);
            normalizedWords.add(mapped);
        }

        return String.join(" ", normalizedWords);
    }

    /**
     * 提取门牌号
     */
    private static String extractHouseNumber(String address) {
        Pattern pattern = Pattern.compile("^\\d+");
        java.util.regex.Matcher matcher = pattern.matcher(address.trim());
        if (matcher.find()) {
            return matcher.group();
        }
        return "";
    }

    /**
     * 提取公寓/单元号
     */
    private static String extractUnitNumber(String address) {
        // 匹配 apt, #, unit 等后面的数字
        Pattern pattern = Pattern.compile("(?:apt|apartment|unit|ste|suite|#)\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(address);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    /**
     * 综合地址相似度计算（适用于你的场景）
     */
    public static double calculateAddressSimilarity(String addr1, String addr2) {
        if (addr1 == null || addr2 == null) return 0;
        if (addr1.equalsIgnoreCase(addr2)) return 1.0;

        String norm1 = normalizeAddress(addr1);
        String norm2 = normalizeAddress(addr2);

        // 1. 提取门牌号
        String houseNum1 = extractHouseNumber(norm1);
        String houseNum2 = extractHouseNumber(norm2);

        // 2. 提取单元号
        String unit1 = extractUnitNumber(addr1);
        String unit2 = extractUnitNumber(addr2);

        // 3. 移除门牌号和单元号后的地址主体
        String body1 = norm1.replaceFirst("^\\d+", "").trim();
        String body2 = norm2.replaceFirst("^\\d+", "").trim();

        // 移除单元号信息
        body1 = body1.replaceAll("(?:apt|apartment|unit|ste|suite|#)\\s*\\d+", "").trim();
        body2 = body2.replaceAll("(?:apt|apartment|unit|ste|suite|#)\\s*\\d+", "").trim();

        // 4. 计算各部分相似度权重
        double houseWeight = 0.3;   // 门牌号权重
        double bodyWeight = 0.6;    // 地址主体权重
        double unitWeight = 0.1;    // 单元号权重

        // 门牌号相似度
        double houseSimilarity = houseNum1.equals(houseNum2) ? 1.0 : 0.0;

        // 地址主体相似度（使用编辑距离）
        double bodySimilarity = levenshteinSimilarity(body1, body2);

        // 单元号相似度
        double unitSimilarity = unit1.equals(unit2) ? 1.0 :
                                (unit1.isEmpty() || unit2.isEmpty()) ? 0.5 : 0.0;

        // 综合得分
        double totalSimilarity = houseSimilarity * houseWeight +
                                 bodySimilarity * bodyWeight +
                                 unitSimilarity * unitWeight;

        return totalSimilarity;
    }

    /**
     * 编辑距离相似度
     */
    private static double levenshteinSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0;

        int distance = levenshteinDistance(s1, s2);
        int maxLen = Math.max(s1.length(), s2.length());

        if (maxLen == 0) return 1.0;
        return 1.0 - (double) distance / maxLen;
    }

    private static int levenshteinDistance(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.min(Math.min(
                                                dp[i - 1][j] + 1,
                                                dp[i][j - 1] + 1),
                                        dp[i - 1][j - 1] + 1
                    );
                }
            }
        }

        return dp[m][n];
    }
}

