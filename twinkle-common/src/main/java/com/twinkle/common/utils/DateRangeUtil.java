package com.twinkle.common.utils;

import cn.hutool.core.util.ObjectUtil;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DateRangeUtil {

  public static final String WEEKLY = "weekly";
  public static final String MONTHLY = "monthly";
  public static final String YOY = "YoY";
  public static final String MOM = "MoM";
  public static final String DATE_START = "dateStart";
  public static final String DATE_END = "dateEnd";
  public static final String YEAR = "year";
  public static final String WEEK = "week";
  public static final String MONTH = "month";
  private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

  /**
   * 获取日期范围
   *
   * @param dateStart 起始日期（周格式 yyyy-MM-dd，月格式 yyyy-MM）
   * @param dateEnd 结束日期（格式 yyyy-MM-dd，月格式 yyyy-MM）
   * @param dateType 日期类型（weekly-周，monthly-月）
   * @param calcMethod 计算方式（MOM-环比，YOY-同比）
   * @return 计算后的日期范围
   */
  public static Map<String, String> getDateRange(
      String dateStart, String dateEnd, String dateType, String calcMethod) {

    if (YOY.equalsIgnoreCase(calcMethod)) {
      Map<String, Map<String, Integer>> yoyMap = getYoyDateRange(dateStart, dateEnd, dateType);
      return buildDateRange(yoyMap, dateType);
    } else if (MOM.equalsIgnoreCase(calcMethod)) {
      Map<String, Map<String, Integer>> momMap = getMomDateRange(dateStart, dateEnd, dateType);
      return buildDateRange(momMap, dateType);
    } else {
      throw new RuntimeException("Invalid calc method!");
    }
  }

  /**
   * 填充时间范围
   *
   * <p>给定时间起始值、结束值和日期类型（weekly-周-yyyy-MM-dd，monthly-月-yyyy-MM）
   *
   * <p>当两个日期相等时，默认往前多增加三个间隔的日期(weekly-相差小于等于6天，monthly-同一个月)
   *
   * <p>按照时间先后的顺序返回日期列表
   *
   * @param dateStart 起始日期（周格式 yyyy-MM-dd，月格式 yyyy-MM）
   * @param dateEnd 结束日期（格式 yyyy-MM-dd，月格式 yyyy-MM）
   * @param dateType 日期类型（weekly-周，monthly-月）
   * @return 日期列表 [{dateStart=2023-12-04, dateEnd=2023-12-11}, ...]
   */
  public static List<Map<String, String>> fillDateRange(
      String dateStart, String dateEnd, String dateType) {
    DateTimeFormatter formatter;
    if (dateType.equals(WEEKLY)) {
      formatter = DAY_FORMATTER;
    } else if (dateType.equals(MONTHLY)) {
      formatter = MONTH_FORMATTER;
    } else {
      throw new IllegalArgumentException("Invalid date type. Expected 'weekly' or 'monthly'.");
    }

    List<Map<String, String>> dateRange = new ArrayList<>();
    if (dateType.equals(WEEKLY)) {
      fillWeekDateRange(dateStart, dateEnd, formatter, dateRange);
    } else {
      fillMonthDateRange(dateStart, dateEnd, formatter, dateRange);
    }

    return dateRange;
  }

  public static int getWeeksIntervals(String dateStart, String dateEnd) {
    LocalDate startDate = parseWeeklyDate(dateStart);
    LocalDate endDate = parseWeeklyDate(dateEnd);
    return (int) ChronoUnit.WEEKS.between(startDate, endDate);
  }

  public static int getMonthIntervals(String dateStart, String dateEnd) {
    YearMonth startMonth = YearMonth.parse(dateStart);
    YearMonth endMonth = YearMonth.parse(dateEnd);
    return (int) ChronoUnit.MONTHS.between(startMonth, endMonth);
  }

  public static String getMonthFirstDay(String dateStart) {
    YearMonth yearMonth = YearMonth.parse(dateStart, MONTH_FORMATTER);
    return yearMonth.atDay(1).format(DAY_FORMATTER);
  }

  public static String getMonthLastDay(String dateStart) {
    YearMonth yearMonth = YearMonth.parse(dateStart, MONTH_FORMATTER);
    return yearMonth.atEndOfMonth().format(DAY_FORMATTER);
  }

  private static void fillMonthDateRange(
      String dateStart,
      String dateEnd,
      DateTimeFormatter formatter,
      List<Map<String, String>> dateRange) {
    // 对于 monthly 类型，使用 YearMonth 处理
    YearMonth start = YearMonth.parse(dateStart, formatter);
    YearMonth end = YearMonth.parse(dateEnd, formatter);

    // 如果 startDate 和 endDate 相等，减去三个月
    if (start.equals(end)) {
      start = start.minusMonths(3);
    }

    YearMonth currentMonth = start;
    while (!currentMonth.isAfter(end)) {
      Map<String, String> dateMap = new HashMap<>();
      dateMap.put(DATE_START, currentMonth.format(formatter));
      dateMap.put(DATE_END, currentMonth.format(formatter));
      dateRange.add(dateMap);

      // 按月增加
      currentMonth = currentMonth.plusMonths(1);
    }
  }

  private static void fillWeekDateRange(
      String dateStart,
      String dateEnd,
      DateTimeFormatter formatter,
      List<Map<String, String>> dateRange) {

    LocalDate start = LocalDate.parse(dateStart, formatter);
    LocalDate end = LocalDate.parse(dateEnd, formatter);

    // 如果 startDate 和 endDate 相等，减去三周
    if (end.minusDays(6).isEqual(start) || end.minusDays(6).isBefore(start)) {
      start = start.minusWeeks(3);
    }

    LocalDate currentStartDate = start;
    while (!currentStartDate.isAfter(end)) {
      LocalDate currentEndDate = currentStartDate.plusDays(6); // 一周的结束日期
      if (currentEndDate.isAfter(end)) {
        currentEndDate = end; // 确保结束日期不超过给定的 endDate
      }

      Map<String, String> dateMap = new HashMap<>();
      dateMap.put(DATE_START, currentStartDate.format(formatter));
      dateMap.put(DATE_END, currentEndDate.format(formatter));
      dateRange.add(dateMap);

      // 按周增加
      currentStartDate = currentStartDate.plusWeeks(1);
    }
  }

  private static Map<String, Map<String, Integer>> getYoyDateRange(
      String dateStart, String dateEnd, String dateType) {
    Map<String, Map<String, Integer>> map = new HashMap<>();
    if (WEEKLY.equals(dateType)) {
      Map<String, Integer> startWeek = getYoyWeek(dateStart);
      Map<String, Integer> endWeek = getYoyWeek(dateEnd);
      map.put(DATE_START, startWeek);
      map.put(DATE_END, endWeek);
    } else if (MONTHLY.equals(dateType)) {
      Map<String, Integer> startMonth = getYoyMonth(dateStart);
      Map<String, Integer> endMonth = getYoyMonth(dateEnd);
      map.put(DATE_START, startMonth);
      map.put(DATE_END, endMonth);
    } else {
      throw new RuntimeException("Invalid date type. Expected 'weekly' or 'monthly'.");
    }
    return map;
  }

  private static Map<String, Map<String, Integer>> getMomDateRange(
      String dateStart, String dateEnd, String dateType) {
    Map<String, Map<String, Integer>> map = new HashMap<>();
    if (WEEKLY.equals(dateType)) {
      int weeksIntervals = getWeeksIntervals(dateStart, dateEnd);
      Map<String, Integer> startWeekAndYear = getMomWeek(dateStart, weeksIntervals);
      Map<String, Integer> endWeekAndYear = getMomWeek(dateEnd, weeksIntervals);
      map.put(DATE_START, startWeekAndYear);
      map.put(DATE_END, endWeekAndYear);
    } else if (MONTHLY.equals(dateType)) {
      int monthIntervals = getMonthIntervals(dateStart, dateEnd);
      Map<String, Integer> startMonth = getMomMonth(dateStart, monthIntervals);
      Map<String, Integer> endMonth = getMomMonth(dateEnd, monthIntervals);
      map.put(DATE_START, startMonth);
      map.put(DATE_END, endMonth);
    } else {
      throw new RuntimeException("Invalid date type!");
    }
    return map;
  }

  private static Map<String, String> buildDateRange(
      Map<String, Map<String, Integer>> yoyMap, String dateType) {
    if (WEEKLY.equalsIgnoreCase(dateType)) {
      int startYear = yoyMap.get(DATE_START).get(YEAR);
      int startWeek = yoyMap.get(DATE_START).get(WEEK);
      int endYear = yoyMap.get(DATE_END).get(YEAR);
      int endWeek = yoyMap.get(DATE_END).get(WEEK);

      LocalDate startOfWeek =
          LocalDate.now()
              .withYear(startYear)
              .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, startWeek)
              .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

      LocalDate endOfWeek =
          LocalDate.now()
              .withYear(endYear)
              .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, endWeek)
              .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
              .plusDays(6);
      Map<String, String> dateRange = new HashMap<>();
      dateRange.put(DATE_START, startOfWeek.format(DAY_FORMATTER));
      dateRange.put(DATE_END, endOfWeek.format(DAY_FORMATTER));
      return dateRange;
    } else {
      int startYear = yoyMap.get(DATE_START).get(YEAR);
      int startMonth = yoyMap.get(DATE_START).get(MONTH);
      int endYear = yoyMap.get(DATE_END).get(YEAR);
      int endMonth = yoyMap.get(DATE_END).get(MONTH);

      LocalDate startDayOfMonth = LocalDate.of(startYear, startMonth, 1);

      LocalDate endDayOfMonth = LocalDate.of(endYear, endMonth, 1);

      Map<String, String> dateRange = new HashMap<>();
      dateRange.put(DATE_START, startDayOfMonth.format(MONTH_FORMATTER));
      dateRange.put(DATE_END, endDayOfMonth.format(MONTH_FORMATTER));
      return dateRange;
    }
  }

  /**
   * 获取当前年和周
   *
   * @param dateStr yyyy-MM-dd 格式日期
   * @return 年和周信息
   */
  private static Map<String, Integer> getWeekAndYear(String dateStr) {
    LocalDate date = parseWeeklyDate(dateStr);

    // **判断是否为周日，如果是周日默认加一天**
    // **这里很重要，能避免周日作为一周作为起始日与ISO标准不一致的问题**
    if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
      date = date.plusDays(1);
    }

    Map<String, Integer> weekInfo = new HashMap<>();
    weekInfo.put(YEAR, date.get(IsoFields.WEEK_BASED_YEAR));
    weekInfo.put(WEEK, date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    return weekInfo;
  }

  /**
   * 获取同比年和周
   *
   * @param dateStr yyyy-MM-dd 格式日期
   * @return 年和周信息
   */
  private static Map<String, Integer>  getYoyWeek(String dateStr) {
    Map<String, Integer> map = getWeekAndYear(dateStr);
    if (ObjectUtil.isNotEmpty(map)) {
      map.put(YEAR, map.get(YEAR) - 1);
    }
    return map;
  }

  /**
   * 获取环比年和周
   *
   * @param dateStr yyyy-MM-dd 格式日期
   * @return 年和周信息
   */
  private static Map<String, Integer> getMomWeek(String dateStr, Integer weekInterval) {
    LocalDate date = parseWeeklyDate(dateStr);
    date = date.minusDays(7L * (weekInterval + 1));
    dateStr = date.format(DAY_FORMATTER);
    return getWeekAndYear(dateStr);
  }

  /**
   * 获取同比年月
   *
   * @param dateStart yyyy-MM 月份
   * @return 年和月信息
   */
  private static Map<String, Integer> getYoyMonth(String dateStart) {
    YearMonth yearMonth = YearMonth.parse(dateStart, MONTH_FORMATTER);
    Map<String, Integer> monthMap = new HashMap<>();
    monthMap.put(YEAR, yearMonth.getYear() - 1);
    monthMap.put(MONTH, yearMonth.getMonthValue());
    return monthMap;
  }

  /**
   * 获取环比年月
   *
   * @param dateStart yyyy-MM 月份
   * @return 年和月信息
   */
  private static Map<String, Integer> getMomMonth(String dateStart, Integer monthInterval) {
    YearMonth yearMonth =
        YearMonth.parse(dateStart, MONTH_FORMATTER).minusMonths(monthInterval + 1);
    Map<String, Integer> monthMap = new HashMap<>();
    monthMap.put(YEAR, yearMonth.getYear());
    monthMap.put(MONTH, yearMonth.getMonthValue());
    return monthMap;
  }

  private static LocalDate parseWeeklyDate(String dateStr) {
    try {
      return LocalDate.parse(dateStr, DAY_FORMATTER);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("无法解析的周日期格式: " + dateStr, e);
    }
  }
}

