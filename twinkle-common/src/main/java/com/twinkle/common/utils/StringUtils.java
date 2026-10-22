package com.twinkle.common.utils;

import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.text.StrFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.util.AntPathMatcher;
import java.util.stream.Collectors;
import org.springframework.util.AntPathMatcher;

/**
 * 字符串工具类
 *
 * @author twinkle
 */
public class StringUtils extends org.apache.commons.lang3.StringUtils
{
    /** 空字符串 */
    private static final String NULLSTR = "";

    /** 下划线 */
    private static final char SEPARATOR = '_';

    /** 星号 */
    private static final char ASTERISK = '*';

  private static final String COMMA = ",";

  private static final Pattern PATTERN = Pattern.compile("\\s+");

  /**
   * 获取参数不为空值
   *
   * @param value defaultValue 要判断的value
   * @return value 返回值
   */
  public static <T> T nvl(T value, T defaultValue) {
    return value != null ? value : defaultValue;
  }

    /**
     * * 判断一个Collection是否为空， 包含List，Set，Queue
     *
     * @param coll 要判断的Collection
     * @return true：为空 false：非空
     */
    public static boolean isEmpty(Collection<?> coll)
    {
        return isNull(coll) || coll.isEmpty();
    }

    /**
     * * 判断一个Collection是否非空，包含List，Set，Queue
     *
     * @param coll 要判断的Collection
     * @return true：非空 false：空
     */
    public static boolean isNotEmpty(Collection<?> coll)
    {
        return !isEmpty(coll);
    }

    /**
     * * 判断一个对象数组是否为空
     *
     * @param objects 要判断的对象数组
     ** @return true：为空 false：非空
     */
    public static boolean isEmpty(Object[] objects)
    {
        return isNull(objects) || (objects.length == 0);
    }

    /**
     * * 判断一个对象数组是否非空
     *
     * @param objects 要判断的对象数组
     * @return true：非空 false：空
     */
    public static boolean isNotEmpty(Object[] objects)
    {
        return !isEmpty(objects);
    }

    /**
     * * 判断一个Map是否为空
     *
     * @param map 要判断的Map
     * @return true：为空 false：非空
     */
    public static boolean isEmpty(Map<?, ?> map)
    {
        return isNull(map) || map.isEmpty();
    }

    /**
     * * 判断一个Map是否为空
     *
     * @param map 要判断的Map
     * @return true：非空 false：空
     */
    public static boolean isNotEmpty(Map<?, ?> map)
    {
        return !isEmpty(map);
    }

    /**
     * * 判断一个字符串是否为空串
     *
     * @param str String
     * @return true：为空 false：非空
     */
    public static boolean isEmpty(String str)
    {
        return isNull(str) || NULLSTR.equals(str.trim());
    }

    /**
     * * 判断一个字符串是否为非空串
     *
     * @param str String
     * @return true：非空串 false：空串
     */
    public static boolean isNotEmpty(String str)
    {
        return !isEmpty(str);
    }

    /**
     * * 判断一个对象是否为空
     *
     * @param object Object
     * @return true：为空 false：非空
     */
    public static boolean isNull(Object object)
    {
        return object == null;
    }

    /**
     * * 判断一个对象是否非空
     *
     * @param object Object
     * @return true：非空 false：空
     */
    public static boolean isNotNull(Object object)
    {
        return !isNull(object);
    }

    /**
     * * 判断一个对象是否是数组类型（Java基本型别的数组）
     *
     * @param object 对象
     * @return true：是数组 false：不是数组
     */
    public static boolean isArray(Object object)
    {
        return isNotNull(object) && object.getClass().isArray();
    }

    /**
     * 去空格
     */
    public static String trim(String str)
    {
        return (str == null ? "" : str.trim());
    }

    /**
     * 替换指定字符串的指定区间内字符为"*"
     *
     * @param str 字符串
     * @param startInclude 开始位置（包含）
     * @param endExclude 结束位置（不包含）
     * @return 替换后的字符串
     */
    public static String hide(CharSequence str, int startInclude, int endExclude)
    {
        if (isEmpty(str))
        {
            return NULLSTR;
        }
        final int strLength = str.length();
        if (startInclude > strLength)
        {
            return NULLSTR;
        }
        if (endExclude > strLength)
        {
            endExclude = strLength;
        }
        if (startInclude > endExclude)
        {
            // 如果起始位置大于结束位置，不替换
            return NULLSTR;
        }
        final char[] chars = new char[strLength];
        for (int i = 0; i < strLength; i++)
        {
            if (i >= startInclude && i < endExclude)
            {
                chars[i] = ASTERISK;
            }
            else
            {
                chars[i] = str.charAt(i);
            }
        }
        return new String(chars);
    }

    /**
     * 截取字符串
     *
     * @param str 字符串
     * @param start 开始
     * @return 结果
     */
    public static String substring(final String str, int start)
    {
        if (str == null)
        {
            return NULLSTR;
        }

        if (start < 0)
        {
            start = str.length() + start;
        }

        if (start < 0)
        {
            start = 0;
        }
        if (start > str.length())
        {
            return NULLSTR;
        }

        return str.substring(start);
    }

      /**
       * 截取字符串指定字符后的内容
       *
       * <p>不含分隔符，或分隔符在末尾，返回原字符串
       *
       * @param str 原字符串
       * @param separator 指定字段
       * @param isLastSeparator 是否最后一个separator
       * @return 截取后的内容
       */
      public static String subAfter(String str, String separator, boolean isLastSeparator) {
        if (str == null || separator == null || separator.isEmpty()) {
            return str;
        }

        int index = isLastSeparator ? str.lastIndexOf(separator) : str.indexOf(separator);
        if (index == -1 || index + separator.length() >= str.length()) {
            return str;
        }

        return str.substring(index + separator.length());
    }

    /**
     * 截取字符串
     *
     * @param str 字符串
     * @param start 开始
     * @param end 结束
     * @return 结果
     */
    public static String substring(final String str, int start, int end)
    {
        if (str == null)
        {
            return NULLSTR;
        }

        if (end < 0)
        {
            end = str.length() + end;
        }
        if (start < 0)
        {
            start = str.length() + start;
        }

    if (end > str.length()) {
      end = str.length();
    }

    if (start > end) {
      return NULLSTR;
    }

    if (start < 0) {
      start = 0;
    }
    if (end < 0) {
      end = 0;
    }

    return str.substring(start, end);
  }

  /**
   * 判断是否为空，并且不是空白字符
   *
   * @param str 要判断的value
   * @return 结果
   */
  public static boolean hasText(String str) {
    return (str != null && !str.isEmpty() && containsText(str));
  }

  private static boolean containsText(CharSequence str) {
    int strLen = str.length();
    for (int i = 0; i < strLen; i++) {
      if (!Character.isWhitespace(str.charAt(i))) {
        return true;
      }
    }
    return false;
  }

  /**
   * 格式化文本, {} 表示占位符<br>
   * 此方法只是简单将占位符 {} 按照顺序替换为参数<br>
   * 如果想输出 {} 使用 \\转义 { 即可，如果想输出 {} 之前的 \ 使用双转义符 \\\\ 即可<br>
   * 例：<br>
   * 通常使用：format("this is {} for {}", "a", "b") -> this is a for b<br>
   * 转义{}： format("this is \\{} for {}", "a", "b") -> this is \{} for a<br>
   * 转义\： format("this is \\\\{} for {}", "a", "b") -> this is \a for b<br>
   *
   * @param template 文本模板，被替换的部分用 {} 表示
   * @param params 参数值
   * @return 格式化后的文本
   */
  public static String format(String template, Object... params) {
    if (isEmpty(params) || isEmpty(template)) {
      return template;
    }
    return StrFormatter.format(template, params);
  }

  /**
   * 是否为http(s)://开头
   *
   * @param link 链接
   * @return 结果
   */
  public static boolean ishttp(String link) {
    return StringUtils.startsWithAny(link, Constants.HTTP, Constants.HTTPS);
  }

  /**
   * 字符串转set
   *
   * @param str 字符串
   * @param sep 分隔符
   * @return set集合
   */
  public static final Set<String> str2Set(String str, String sep) {
    return new HashSet<String>(str2List(str, sep, true, false));
  }

  /**
   * 字符串转list
   *
   * @param str 字符串
   * @param sep 分隔符
   * @param filterBlank 过滤纯空白
   * @param trim 去掉首尾空白
   * @return list集合
   */
  public static final List<String> str2List(String str, String sep, boolean filterBlank, boolean trim) {
    List<String> list = new ArrayList<String>();
    if (StringUtils.isEmpty(str)) {
      return list;
    }

    // 过滤空白字符串
    if (filterBlank && StringUtils.isBlank(str)) {
      return list;
    }
    String[] split = str.split(sep);
    for (String string : split) {
      if (filterBlank && StringUtils.isBlank(string)) {
        continue;
      }
      if (trim) {
        string = string.trim();
      }
      list.add(string);
    }

    return list;
  }

  /**
   * 判断给定的collection列表中是否包含数组array 判断给定的数组array中是否包含给定的元素value
   *
   * @param collection 给定的集合
   * @param array 给定的数组
   * @return boolean 结果
   */
  public static boolean containsAny(Collection<String> collection, String... array) {
    if (isEmpty(collection) || isEmpty(array)) {
      return false;
    } else {
      for (String str : array) {
        if (collection.contains(str)) {
          return true;
        }
      }
      return false;
    }
  }

  /**
   * 查找指定字符串是否包含指定字符串列表中的任意一个字符串同时串忽略大小写
   *
   * @param cs 指定字符串
   * @param searchCharSequences 需要检查的字符串数组
   * @return 是否包含任意一个字符串
   */
  public static boolean containsAnyIgnoreCase(CharSequence cs, CharSequence... searchCharSequences) {
    if (isEmpty(cs) || isEmpty(searchCharSequences)) {
      return false;
    }
    for (CharSequence testStr : searchCharSequences) {
      if (containsIgnoreCase(cs, testStr)) {
        return true;
      }
    }
    return false;
  }

  /** 驼峰转下划线命名 */
  public static String toUnderScoreCase(String str) {
    if (str == null) {
      return null;
    }
    StringBuilder sb = new StringBuilder();
    // 前置字符是否大写
    boolean preCharIsUpperCase = true;
    // 当前字符是否大写
    boolean curreCharIsUpperCase = true;
    // 下一字符是否大写
    boolean nexteCharIsUpperCase = true;
    for (int i = 0; i < str.length(); i++) {
      char c = str.charAt(i);
      if (i > 0) {
        preCharIsUpperCase = Character.isUpperCase(str.charAt(i - 1));
      } else {
        preCharIsUpperCase = false;
      }

      curreCharIsUpperCase = Character.isUpperCase(c);

      if (i < (str.length() - 1)) {
        nexteCharIsUpperCase = Character.isUpperCase(str.charAt(i + 1));
      }

      if (preCharIsUpperCase && curreCharIsUpperCase && !nexteCharIsUpperCase) {
        sb.append(SEPARATOR);
      } else if ((i != 0 && !preCharIsUpperCase) && curreCharIsUpperCase) {
        sb.append(SEPARATOR);
      }
      sb.append(Character.toLowerCase(c));
    }

    return sb.toString();
  }

  /**
   * 是否包含字符串
   *
   * @param str 验证字符串
   * @param strs 字符串组
   * @return 包含返回true
   */
  public static boolean inStringIgnoreCase(String str, String... strs) {
    if (str != null && strs != null) {
      for (String s : strs) {
        if (str.equalsIgnoreCase(trim(s))) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * 将下划线大写方式命名的字符串转换为驼峰式。如果转换前的下划线大写方式命名的字符串为空，则返回空字符串。 例如：HELLO_WORLD->HelloWorld
   *
   * @param name 转换前的下划线大写方式命名的字符串
   * @return 转换后的驼峰式命名的字符串
   */
  public static String convertToCamelCase(String name) {
    StringBuilder result = new StringBuilder();
    // 快速检查
    if (name == null || name.isEmpty()) {
      // 没必要转换
      return "";
    } else if (!name.contains("_")) {
      // 不含下划线，仅将首字母大写
      return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
    // 用下划线将原始字符串分割
    String[] camels = name.split("_");
    for (String camel : camels) {
      // 跳过原始字符串中开头、结尾的下换线或双重下划线
      if (camel.isEmpty()) {
        continue;
      }
      // 首字母大写
      result.append(camel.substring(0, 1).toUpperCase());
      result.append(camel.substring(1).toLowerCase());
    }
    return result.toString();
  }

  /** 驼峰式命名法 例如：user_name->userName */
  public static String toCamelCase(String s) {
    if (s == null) {
      return null;
    }
    if (s.indexOf(SEPARATOR) == -1) {
      return s;
    }
    s = s.toLowerCase();
    StringBuilder sb = new StringBuilder(s.length());
    boolean upperCase = false;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);

      if (c == SEPARATOR) {
        upperCase = true;
      } else if (upperCase) {
        sb.append(Character.toUpperCase(c));
        upperCase = false;
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }

  /**
   * 查找指定字符串是否匹配指定字符串列表中的任意一个字符串
   *
   * @param str 指定字符串
   * @param strs 需要检查的字符串数组
   * @return 是否匹配
   */
  public static boolean matches(String str, List<String> strs) {
    if (isEmpty(str) || isEmpty(strs)) {
      return false;
    }
    for (String pattern : strs) {
      if (isMatch(pattern, str)) {
        return true;
      }
    }
    return false;
  }

  /**
   * 判断url是否与规则配置: ? 表示单个字符; * 表示一层路径内的任意字符串，不可跨层级; ** 表示任意层路径;
   *
   * @param pattern 匹配规则
   * @param url 需要匹配的url
   * @return
   */
  public static boolean isMatch(String pattern, String url) {
    AntPathMatcher matcher = new AntPathMatcher();
    return matcher.match(pattern, url);
  }

  @SuppressWarnings("unchecked")
  public static <T> T cast(Object obj) {
    return (T) obj;
  }

  /**
   * 数字左边补齐0，使之达到指定长度。注意，如果数字转换为字符串后，长度大于size，则只保留 最后size个字符。
   *
   * @param num 数字对象
   * @param size 字符串指定长度
   * @return 返回数字的字符串格式，该字符串为指定长度。
   */
  public static final String padl(final Number num, final int size) {
    return padl(num.toString(), size, '0');
  }

  /**
   * 字符串左补齐。如果原始字符串s长度大于size，则只保留最后size个字符。
   *
   * @param s 原始字符串
   * @param size 字符串指定长度
   * @param c 用于补齐的字符
   * @return 返回指定长度的字符串，由原字符串左补齐或截取得到。
   */
  public static final String padl(final String s, final int size, final char c) {
    final StringBuilder sb = new StringBuilder(size);
    if (s != null) {
      final int len = s.length();
      if (s.length() <= size) {
        for (int i = size - len; i > 0; i--) {
          sb.append(c);
        }
        sb.append(s);
      } else {
        return s.substring(len - size, len);
      }
    } else {
      for (int i = size; i > 0; i--) {
        sb.append(c);
      }
    }
    return sb.toString();
  }

  /**
   * 将0-100以内数字转换为中文
   *
   * @param number 数字
   * @return 中文数字
   */
  public static String convertNumberToChinese(int number) {
    if (number < 0 || number > 99) {
      return String.valueOf(number);
    }

    String[] chineseNumbs = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九"};
    String[] chineseDigits = {"", "", "十", "百"};

    // 分离十位和个位
    int ten = number / 10;
    int bit = number % 10;
    int unit = String.valueOf(number).length();

    // 构建中文字符串
    StringBuilder result = new StringBuilder();
    if (ten > 0 && bit > 0) {
      result.append(chineseNumbs[ten]).append(chineseDigits[unit]).append(chineseNumbs[bit]);
    } else if (ten > 0) {
      result.append(chineseNumbs[ten]).append(chineseDigits[unit]);
    } else {
      result.append(chineseNumbs[bit]);
    }

    return result.toString(); // 特殊处理"10"的情况
  }

  /**
   * 校验是否为指定格式
   *
   * @param input 待校验的字符串
   * @param regex 正则表达式
   * @return 结果
   */
  public static boolean validateFormat(String input, String regex) {
    if (StringUtils.isEmpty(input) || StringUtils.isEmpty(regex)) {
      return false;
    }
    Pattern pattern = Pattern.compile(regex);
    Matcher matcher = pattern.matcher(input);
    return matcher.matches();
  }

  /**
   * 计算字符串中特殊字符的个数
   *
   * @param input 待计算字符串
   * @param specialChar 特殊字符
   * @return 特殊字符的个数
   */
  public static int countSpecialChar(String input, char specialChar) {
    // 对特殊字符进行正则转义
    String regex = Pattern.quote(String.valueOf(specialChar));
    Pattern pattern = Pattern.compile(regex);
    Matcher matcher = pattern.matcher(input);

    int count = 0;
    while (matcher.find()) {
      count++;
    }
    return count;
  }

  public static String replaceAll(String input, String regex, String replacement) {
    if (StringUtils.isEmpty(input) || StringUtils.isEmpty(regex) || StringUtils.isEmpty(replacement)) {
      return input;
    }
    return input.replaceAll(regex, replacement);
  }

  /**
   * 替换字符串中的多个空白字符（空格、制表符、换行等）为一个普通空格
   *
   * @param input 输入字符串
   * @return 压缩空白后的字符串，null 安全
   */
  public static String normalizeWhitespace(String input) {
    return input == null ? null : input.trim().replaceAll("\\s{2,}", " ");
  }

  public static String ifBlank(String value, String defaultValue) {
    return isBlank(value) ? defaultValue : value;
  }

  /**
   * 分割字符串，重新组合，去重
   *
   * @param newStr 新字符串
   * @param oldStr 旧字符串
   * @param delimiter 分割符
   * @return 新字符串
   */
  public static String splitAndJoin(String newStr, String oldStr, String delimiter) {
    // 拆分已有标签，过滤空值，使用 LinkedHashSet 保持顺序并去重
    Set<String> strSet =
            Optional.ofNullable(oldStr)
                    .map(
                            tag ->
                                    Arrays.stream(tag.split(delimiter))
                                          .filter(s -> !s.isBlank())
                                          .collect(Collectors.toCollection(LinkedHashSet::new)))
                    .orElseGet(LinkedHashSet::new);

    // 添加新标签
    strSet.add(newStr);

    return String.join(",", strSet);
  }

  /**
   * 判断字符串 A 是否包含元素 B（按分隔符切分后精确匹配）
   * @param a 原始字符串
   * @param delimiter 分隔符
   * @param b 待匹配元素
   * @return 是否包含
   */
  public static boolean containsElement(String a, String delimiter, String b) {
    if (a == null
        || a.isEmpty()
        || delimiter == null
        || delimiter.isEmpty()
        || b == null
        || b.isEmpty()) {
      return false;
    }
    String[] parts = a.split(delimiter, -1);
    for (String part : parts) {
      if (part.equals(b)) {
        return true;
      }
    }
    return false;
  }

  /**
   * 判断字符串 A 是否包含元素 B（按分隔符切分后精确匹配）
   *
   * <p>默认分割符为","
   *
   * @param a 原始字符串
   * @param b 待匹配元素
   * @return 是否包含
   */
  public static boolean containsElement(String a, String b) {
    return containsElement(a, COMMA, b);
  }

  /**
   * 判断字符串 A 是否包含元素 B，如果包含则替换为 C
   * @param a 原始字符串
   * @param delimiter 分隔符
   * @param b 待匹配元素
   * @param c 替换元素
   * @return 替换后的字符串
   */
  public static String replaceElement(String a, String delimiter, String b, String c) {
    if (a == null
        || a.isEmpty()
        || delimiter == null
        || delimiter.isEmpty()
        || b == null
        || b.isEmpty()) {
      return a;
    }
    String[] parts = a.split(delimiter, -1);
    for (int i = 0; i < parts.length; i++) {
      if (parts[i].equals(b)) {
        parts[i] = c;
      }
    }
    return String.join(delimiter, parts);
  }

  /**
   * 判断字符串 A 是否包含元素 B，如果包含则替换为 C
   *
   * <p>默认分割符为","
   *
   * @param a 原始字符串
   * @param b 待匹配元素
   * @param c 替换元素
   * @return 替换后的字符串
   */
  public static String replaceElement(String a, String b, String c) {
    return replaceElement(a, COMMA, b, c);
  }

  //过滤多个空格
  public static String trimMultipleBlanks(String input) {
    if (input == null) {
      return null;
    }
    // 先去除首尾空格，然后替换中间多个空格
    return StringUtils.PATTERN.matcher(input.trim()).replaceAll(" ");
  }
}

