package com.twinkle.compat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.twinkle.common.config.AliDingTalkConfig;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.config.TwinkleConfig;
import com.twinkle.common.server.OSSService;
import com.twinkle.framework.config.ApplicationConfig;
import com.twinkle.system.service.IFileUploadRecordService;
import com.twinkle.system.service.impl.AliOSSServiceImpl;
import com.twinkle.system.service.impl.FileManagerImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** Exercises platform properties through the main site's configuration and file manager wiring. */
class PlatformCommonConfigurationTest {

  /** The file manager can start with bound properties and no cloud service or database. */
  @Test
  void bindsPlatformPropertiesForTheFileManagerWithoutAliOss() {
    var storage = mock(OSSService.class);
    var uploadRecords = mock(IFileUploadRecordService.class);
    var previousProfile = TwinkleConfig.getProfile();
    var previousCaptchaType = TwinkleConfig.getCaptchaType();
    var previousAddressEnabled = TwinkleConfig.isAddressEnabled();
    var staticProperties = new TwinkleConfig();
    staticProperties.setProfile(null);
    staticProperties.setCaptchaType(null);
    staticProperties.setAddressEnabled(false);
    try {
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
          .withUserConfiguration(
              ApplicationConfig.class, FileManagerImpl.class, AliOSSServiceImpl.class)
          .withBean(OSSService.class, () -> storage)
          .withBean(IFileUploadRecordService.class, () -> uploadRecords)
          .withPropertyValues(
              "oss.provider=minio",
              "twinkle.name=platform-properties-fixture",
              "twinkle.profile=/tmp/twinkle-properties-fixture",
              "twinkle.captcha-type=fixture-captcha",
              "twinkle.address-enabled=true",
              "alioss.bucket-name=fixture-bucket",
              "ali-dingtalk.agent-id=424242")
          .run(
              context -> {
                assertThat(context)
                    .hasNotFailed()
                    .hasSingleBean(FileManagerImpl.class)
                    .hasSingleBean(TwinkleConfig.class)
                    .hasSingleBean(AliOSSConfig.class)
                    .hasSingleBean(AliDingTalkConfig.class)
                    .doesNotHaveBean(AliOSSServiceImpl.class);
                assertThat(context.getBean(TwinkleConfig.class).getName())
                    .isEqualTo("platform-properties-fixture");
                assertThat(TwinkleConfig.getProfile()).isEqualTo("/tmp/twinkle-properties-fixture");
                assertThat(TwinkleConfig.getCaptchaType()).isEqualTo("fixture-captcha");
                assertThat(TwinkleConfig.isAddressEnabled()).isTrue();
                assertThat(context.getBean(AliOSSConfig.class).getBucketName())
                    .isEqualTo("fixture-bucket");
                assertThat(context.getBean(AliDingTalkConfig.class).getAgentId())
                    .isEqualTo(424242L);
                verifyNoInteractions(storage, uploadRecords);
              });
    } finally {
      staticProperties.setProfile(previousProfile);
      staticProperties.setCaptchaType(previousCaptchaType);
      staticProperties.setAddressEnabled(previousAddressEnabled);
    }
  }
}
