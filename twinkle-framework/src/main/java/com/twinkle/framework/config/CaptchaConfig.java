package com.twinkle.framework.config;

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
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 验证码配置。产品 ordinary framework 持有；不经 platform captcha 装配、不新增 feature switch。
 *
 * @author twinkle
 */
@Configuration
public class CaptchaConfig {
  /**
   * @return character captcha producer named {@code captchaProducer}
   */
  @Bean(name = "captchaProducer")
  @ConditionalOnMissingBean(name = "captchaProducer")
  public DefaultKaptcha getKaptchaBean() {
    DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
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
    defaultKaptcha.setConfig(new Config(properties));
    return defaultKaptcha;
  }

  /**
   * @return math captcha producer named {@code captchaProducerMath}
   */
  @Bean(name = "captchaProducerMath")
  @ConditionalOnMissingBean(name = "captchaProducerMath")
  public DefaultKaptcha getKaptchaBeanMath() {
    DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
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
    defaultKaptcha.setConfig(new Config(properties));
    return defaultKaptcha;
  }
}
