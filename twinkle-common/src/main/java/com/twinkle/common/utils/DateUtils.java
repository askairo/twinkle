package com.twinkle.common.utils;

import cn.hutool.core.util.StrUtil;
import java.lang.management.ManagementFactory;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.time.DateFormatUtils;

/**
 * 时间工具类
 *
 * @author twinkle
 */
public class DateUtils extends org.apache.commons.lang3.time.DateUtils {
  public static String YYYY = "yyyy";

  public static String YYYY_MM = "yyyy-MM";

  public static String YYYY_MM_DD = "yyyy-MM-dd";

  public static String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

  public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

  private static String[] parsePatterns = {
    "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM",
    "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM",
    "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"
  };

  /**
   * 获取当前Date型日期
   *
   * @return Date() 当前日期
   */
  public static Date getNowDate() {
    return new Date();
  }

  /**
   * 获取当前日期, 默认格式为yyyy-MM-dd
   *
   * @return String
   */
  public static String getDate() {
    return dateTimeNow(YYYY_MM_DD);
  }

  public static final String getTime() {
    return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
  }

  public static final String dateTimeNow() {
    return dateTimeNow(YYYYMMDDHHMMSS);
  }

  public static final String dateTimeNow(final String format) {
    return parseDateToStr(format, new Date());
  }

  public static final String dateTime(final Date date) {
    return parseDateToStr(YYYY_MM_DD, date);
  }

  public static final String parseDateToStr(final String format, final Date date) {
    return new SimpleDateFormat(format).format(date);
  }

  public static final Date dateTime(final String format, final String ts) {
    try {
      return new SimpleDateFormat(format).parse(ts);
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
  }

  /** 日期路径 即年/月/日 如2018/08/08 */
  public static final String datePath() {
    Date now = new Date();
    return DateFormatUtils.format(now, "yyyy/MM/dd");
  }

  /** 日期路径 即年/月/日 如20180808 */
  public static final String dateTime() {
    Date now = new Date();
    return DateFormatUtils.format(now, "yyyyMMdd");
  }

  /** 日期型字符串转化为日期 格式 */
  public static Date parseDate(Object str) {
    if (str == null) {
      return null;
    }
    try {
      return parseDate(str.toString(), parsePatterns);
    } catch (ParseException e) {
      return null;
    }
  }

  public static LocalDate parseLocalDateTime(String str) {
    if (str == null) {
      return null;
    }
    // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      return LocalDate.parse(str, formatter);
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /** 获取服务器启动时间 */
  public static Date getServerStartDate() {
    long time = ManagementFactory.getRuntimeMXBean().getStartTime();
    return new Date(time);
  }

  /** 计算相差天数 */
  public static int differentDaysByMillisecond(Date date1, Date date2) {
    return Math.abs((int) ((date2.getTime() - date1.getTime()) / (1000 * 3600 * 24)));
  }

  /**
   * 计算时间差
   *
   * @param endDate 最后时间
   * @param startTime 开始时间
   * @return 时间差（天/小时/分钟）
   */
  public static String timeDistance(Date endDate, Date startTime) {
    long nd = 1000 * 24 * 60 * 60;
    long nh = 1000 * 60 * 60;
    long nm = 1000 * 60;
    // long ns = 1000;
    // 获得两个时间的毫秒时间差异
    long diff = endDate.getTime() - startTime.getTime();
    // 计算差多少天
    long day = diff / nd;
    // 计算差多少小时
    long hour = diff % nd / nh;
    // 计算差多少分钟
    long min = diff % nd % nh / nm;
    // 计算差多少秒//输出结果
    // long sec = diff % nd % nh % nm / ns;
    return day + "天" + hour + "小时" + min + "分钟";
  }

  /** 增加 LocalDateTime ==> Date */
  public static Date toDate(LocalDateTime temporalAccessor) {
    ZonedDateTime zdt = temporalAccessor.atZone(ZoneId.systemDefault());
    return Date.from(zdt.toInstant());
  }

  /** 增加 LocalDate ==> Date */
  public static Date toDate(LocalDate temporalAccessor) {
    LocalDateTime localDateTime = LocalDateTime.of(temporalAccessor, LocalTime.of(0, 0, 0));
    ZonedDateTime zdt = localDateTime.atZone(ZoneId.systemDefault());
    return Date.from(zdt.toInstant());
  }

  /**
   * 时间转时间戳(秒)
   *
   * @param localDateTime 时间字符串
   * @return 时间戳
   */
  public static Long toEpochMilli(String localDateTime) {

    if (StrUtil.isBlank(localDateTime)) {
      return null;
    }

    try {
      // 定义自定义的日期时间格式
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

      // 兼容yyyy-MM-dd
      if (localDateTime.length() < 19) {
        localDateTime = localDateTime + " 00:00:00";
      }

      // 使用自定义格式解析日期时间字符串
      LocalDateTime val = LocalDateTime.parse(localDateTime, formatter);

      // 获取时间戳
      return val.toInstant(ZoneOffset.of("+8")).toEpochMilli() / 1000;
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * 时间戳转时间(秒)
   *
   * @param epochMilli 时间戳
   * @return 时间字符串
   */
  public static String toDateTime(Long epochMilli) {

    // 时间戳转时间
    if (epochMilli != null) {
      try {
        return DateUtils.parseDateToStr(YYYY_MM_DD_HH_MM_SS, new Date(epochMilli * 1000));
      } catch (Exception e) {
        return null;
      }
    }
    return null;
  }

  /**
   * 获取当前月份
   *
   * <p>返回long类型月份
   *
   * @return long
   */
  public static long monthNumber() {
    int year = Calendar.getInstance().get(Calendar.YEAR);
    int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
    String monthStr = month < 10 ? "0" + month : month + "";
    return Long.parseLong(year + monthStr);
  }

  public static String formatDayHourDiff(Date lastTime, Date firstTime) {
    if (lastTime == null || firstTime == null) {
      return "";
    }
    long diffMillis = lastTime.getTime() - firstTime.getTime();
    if (diffMillis < 0) {
      diffMillis = -diffMillis; // 保证正数
    }

    long days = TimeUnit.MILLISECONDS.toDays(diffMillis);
    long hoursInMillis = diffMillis - TimeUnit.DAYS.toMillis(days);

    // 把剩余部分转成小时（带小数）
    double hours = hoursInMillis / (1000.0 * 60 * 60);

    return String.format("%d天%.2f小时", days, hours);
  }

  public static String formatDayHourDiff(LocalDateTime end, LocalDateTime start) {
    if (end == null || start == null) {
      return "";
    }

    long diffMillis = Duration.between(start, end).toMillis();
    if (diffMillis < 0) {
      diffMillis = -diffMillis; // 保证正数
    }

    long days = Duration.ofMillis(diffMillis).toDays();
    long hoursInMillis = diffMillis - Duration.ofDays(days).toMillis();

    // 把剩余部分转成小时（带小数）
    double hours = hoursInMillis / (1000.0 * 60 * 60);

    return String.format("%d天%.2f小时", days, hours);
  }

  /**
   * 获取当前月第一天零时零分零秒。
   *
   * @return 当前月第一天零时零分零秒的 Date 对象
   */
  public static String getCurrentMonthFirstDay() {
    LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
    LocalDateTime firstDayOfMonth = LocalDateTime.of(now.getYear(), now.getMonth(), 1, 0, 0, 0);
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM_SS);
    return firstDayOfMonth.format(formatter);
  }
}

