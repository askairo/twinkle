package com.twinkle.system.service;

import com.aliyun.imm20200930.Client;
import com.aliyun.imm20200930.models.GenerateWebofficeTokenResponse;
import com.aliyun.imm20200930.models.WebofficePermission;
import com.aliyun.imm20200930.models.WebofficeWatermark;
import com.aliyun.tea.TeaException;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.core.text.Convert;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.domain.vo.FilePreviewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AliImmService {
  @Autowired private AliOSSConfig ossConfig;
  @Autowired private ISysConfigService configService;

  public FilePreviewVO getFilePreview(String fileId) throws Exception {
    Client client = createClient();
    com.aliyun.imm20200930.models.GenerateWebofficeTokenRequest generateWebofficeTokenRequest =
        new com.aliyun.imm20200930.models.GenerateWebofficeTokenRequest();
    com.aliyun.teautil.models.RuntimeOptions runtime =
        new com.aliyun.teautil.models.RuntimeOptions();
    try {
      generateWebofficeTokenRequest.setProjectName(ossConfig.getImmProjectName());
      // OSS 地址规则为oss://${Bucket}/${Object}，
      // 其中Bucket为和当前项目处于同一地域的 OSS Bucket 名称，Object为包含文件扩展名的文件完整路径。
      String SourceURI = String.format("oss://%s/%s", ossConfig.getBucketName(), fileId);
      WebofficePermission permission = new WebofficePermission();

      // 只读预览
      permission.setReadonly(true);
      // 导出权限
      permission.setExport(true);
      // 复制权限
      permission.setCopy(true);
      generateWebofficeTokenRequest.setSourceURI(SourceURI);
      generateWebofficeTokenRequest.setPermission(permission);
      if (isWatermarkEnabled()) {
        WebofficeWatermark watermark = new WebofficeWatermark();
        watermark.setValue(StringUtils.ifBlank(SecurityUtils.getNickName(), "Twinkle"));
        watermark.setType(1L);
        generateWebofficeTokenRequest.setWatermark(watermark);
      }
      GenerateWebofficeTokenResponse response =
          client.generateWebofficeTokenWithOptions(generateWebofficeTokenRequest, runtime);
      log.info("url:{}", response.getBody().getWebofficeURL());
      return FilePreviewVO.of(
          response.getBody().getAccessToken(),
          response.getBody().getAccessTokenExpiredTime(),
          response.getBody().getRefreshToken(),
          response.getBody().getAccessTokenExpiredTime(),
          response.getBody().getWebofficeURL());

    } catch (TeaException error) {
      // 此处仅做打印展示，请谨慎对待异常处理，在工程项目中切勿直接忽略异常。
      // 错误 message
      log.error(error.getMessage());
      // 诊断地址
      log.error("{}", error.getData().get("Recommend"));
      com.aliyun.teautil.Common.assertAsString(error.message);
    } catch (Exception _error) {
      TeaException error = new TeaException(_error.getMessage(), _error);
      // 此处仅做打印展示，请谨慎对待异常处理，在工程项目中切勿直接忽略异常。
      // 错误 message
      log.error(error.getMessage());
      // 诊断地址
      log.error("{}", error.getData().get("Recommend"));
      com.aliyun.teautil.Common.assertAsString(error.message);
    }
    return null;
  }

  public Client createClient() throws Exception {
    com.aliyun.teaopenapi.models.Config config =
        new com.aliyun.teaopenapi.models.Config()
            .setAccessKeyId(ossConfig.getAccessKey())
            .setAccessKeySecret(ossConfig.getSecretKey())
            .setEndpoint(ossConfig.getImmEndpoint());
    return new com.aliyun.imm20200930.Client(config);
  }

  private boolean isWatermarkEnabled() {
    String watermarkEnabled = configService.selectConfigByKey("sys.file.watermarkEnabled");
    return Convert.toBool(StringUtils.ifBlank(watermarkEnabled, "false"));
  }
}
