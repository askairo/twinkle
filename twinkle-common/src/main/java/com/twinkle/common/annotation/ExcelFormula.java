package com.twinkle.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel template formula configuration.
 *
 * <p>The formula can reference fields in the same head class by field name, for example:
 * outerLengthCm*outerWidthCm*outerHeightCm/100.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelFormula {

  /**
   * Formula expression. Do not include the leading '='.
   */
  String value();

  /**
   * First data row in Excel row number. Default auto-detects the row after the header.
   */
  int firstDataRow() default -1;

  /**
   * Number of template data rows to fill.
   */
  int maxRows() default 1000;
}

