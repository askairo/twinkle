package com.twinkle.platform.starter.captcha;

import static com.google.code.kaptcha.Constants.KAPTCHA_BORDER;
import static com.google.code.kaptcha.Constants.KAPTCHA_BORDER_COLOR;
import static com.google.code.kaptcha.Constants.KAPTCHA_IMAGE_HEIGHT;
import static com.google.code.kaptcha.Constants.KAPTCHA_IMAGE_WIDTH;
import static com.google.code.kaptcha.Constants.KAPTCHA_NOISE_COLOR;
import static com.google.code.kaptcha.Constants.KAPTCHA_NOISE_IMPL;
import static com.google.code.kaptcha.Constants.KAPTCHA_OBSCURIFICATOR_IMPL;
import static com.google.code.kaptcha.Constants.KAPTCHA_SESSION_CONFIG_KEY;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_CHAR_LENGTH;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_CHAR_SPACE;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_FONT_COLOR;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_FONT_NAMES;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_FONT_SIZE;
import static com.google.code.kaptcha.Constants.KAPTCHA_TEXTPRODUCER_IMPL;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import java.util.Properties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/** Character and math captcha producers. Text rendering stays free of system tables. */
@AutoConfiguration
@ConditionalOnClass(DefaultKaptcha.class)
@ConditionalOnProperty(
    prefix = "twinkle.captcha",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class TwinkleCaptchaAutoConfiguration {

  /**
   * @return character captcha producer named {@code captchaProducer}
   */
  @Bean(name = "captchaProducer")
  public DefaultKaptcha captchaProducer() {
    DefaultKaptcha captcha = new DefaultKaptcha();
    Properties properties = new Properties();
    properties.setProperty(KAPTCHA_BORDER, "yes");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_COLOR, "black");
    properties.setProperty(KAPTCHA_IMAGE_WIDTH, "160");
    properties.setProperty(KAPTCHA_IMAGE_HEIGHT, "60");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_SIZE, "38");
    properties.setProperty(KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCode");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "4");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Arial,Courier");
    properties.setProperty(KAPTCHA_OBSCURIFICATOR_IMPL, "com.google.code.kaptcha.impl.ShadowGimpy");
    captcha.setConfig(new Config(properties));
    return captcha;
  }

  /**
   * @return math captcha producer named {@code captchaProducerMath}
   */
  @Bean(name = "captchaProducerMath")
  public DefaultKaptcha captchaProducerMath() {
    DefaultKaptcha captcha = new DefaultKaptcha();
    Properties properties = new Properties();
    properties.setProperty(KAPTCHA_BORDER, "yes");
    properties.setProperty(KAPTCHA_BORDER_COLOR, "105,179,90");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_COLOR, "blue");
    properties.setProperty(KAPTCHA_IMAGE_WIDTH, "160");
    properties.setProperty(KAPTCHA_IMAGE_HEIGHT, "60");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_SIZE, "35");
    properties.setProperty(KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCodeMath");
    properties.setProperty(
        KAPTCHA_TEXTPRODUCER_IMPL, "com.twinkle.framework.config.KaptchaTextCreator");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_SPACE, "3");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "6");
    properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Arial,Courier");
    properties.setProperty(KAPTCHA_NOISE_COLOR, "white");
    properties.setProperty(KAPTCHA_NOISE_IMPL, "com.google.code.kaptcha.impl.NoNoise");
    properties.setProperty(KAPTCHA_OBSCURIFICATOR_IMPL, "com.google.code.kaptcha.impl.ShadowGimpy");
    captcha.setConfig(new Config(properties));
    return captcha;
  }
}
