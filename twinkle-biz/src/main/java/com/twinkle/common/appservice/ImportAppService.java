package com.twinkle.common.appservice;

import com.twinkle.common.domain.DTO.ImportDTO;
import com.twinkle.common.domain.VO.ImportVO;
import com.twinkle.common.utils.DateUtils;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ImportAppService {
  @Autowired private EasyExcelAppService easyExcelAppService;

  /**
   * 处理导入数据
   *
   * @param importDatas 导入数据
   * @param fileName 文件名
   * @param clazz 导入数据类型
   * @return 导入结果
   */
  public <T extends ImportDTO> ImportVO<T> processImportData(
      List<T> importDatas, String fileName, Class<T> clazz) {
    List<T> successDatas = importDatas.stream().filter(T::isSuccess).toList();
    long successCount = successDatas.size();
    long allCount = importDatas.size();
    long failCount = allCount - successCount;
    String message = "成功导入" + successCount + "条数据，失败" + failCount + "条数据";
    String fileId = null;
    if (failCount > 0) {
      // 过滤掉message为空的数据
      List<T> errorDatas = importDatas.stream().filter(T::isFail).toList();
      fileId =
          easyExcelAppService.exportAndUploadToOss(
              String.format("%s_%s.xlsx", fileName, DateUtils.dateTimeNow()), errorDatas, clazz);
    }
    return ImportVO.<T>builder()
        .code(failCount > 0 ? 0 : 1)
        .message(message)
        .fileId(fileId)
        .data(successDatas)
        .build();
  }
}

