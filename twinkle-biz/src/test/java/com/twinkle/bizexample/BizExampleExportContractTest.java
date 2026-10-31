package com.twinkle.bizexample;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.bizexample.appservice.*;
import com.twinkle.bizexample.domain.assembler.BizExampleExportAssembler;
import com.twinkle.bizexample.domain.dto.BizExampleQueryDTO;
import com.twinkle.bizexample.domain.vo.*;
import com.twinkle.common.appservice.ReportTaskAppService;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import java.io.ByteArrayInputStream;
import java.util.*;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class BizExampleExportContractTest {
  /** Clear fixture identity and page state. */
  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
    PageHelper.clearPage();
  }

  /**
   * @param permissions synthetic existing permission set
   */
  private void login(String... permissions) {
    var user = new LoginUser();
    user.setUserId(9L);
    user.setPermissions(Set.of(permissions));
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
  }

  /**
   * @return synthetic source with exact long IDs and formula-looking text
   */
  private BizExampleVO row() {
    return new BizExampleVO(
        "9007199254740993",
        "SUP-01",
        "=1+1",
        "short",
        "012345678901234567",
        "fixture-address",
        "approved",
        "9",
        "Fixture",
        "@not-a-formula",
        0L,
        new Date(0),
        new Date(0),
        List.of(),
        List.of());
  }

  /** String task IDs must use the data overload, not the single-String success message overload. */
  @Test
  void controllerReturnsTaskIdInData() {
    var exports = mock(BizExampleExportAppService.class);
    when(exports.export(any())).thenReturn("9007199254740993");
    var controller =
        new com.twinkle.bizexample.controller.BizExampleController(
            mock(BizExampleAppService.class),
            mock(BizExampleCommandAppService.class),
            mock(BizExampleCreationAppService.class),
            mock(BizExampleApprovalAppService.class),
            exports);
    var response = controller.export(new BizExampleQueryDTO());
    assertEquals("9007199254740993", response.getData());
    assertEquals("导出任务已创建", response.getMsg());
  }

  /** Frozen query cannot change when a request's mutable dates or input object change later. */
  @Test
  void querySnapshotIsIndependent() {
    var query = new BizExampleQueryDTO();
    query.setKeyword("applied");
    query.setStatus("approved");
    query.setCreatedFrom(new Date(1000));
    var copy = BizExampleExportAssembler.snapshot(query);
    query.setKeyword("changed");
    query.getCreatedFrom().setTime(2000);
    assertEquals("applied", copy.getKeyword());
    assertEquals(1000, copy.getCreatedFrom().getTime());
  }

  /** The report path must preserve total during count-only and page queries. */
  @Test
  void rowConversionRetainsPageTotal() {
    var source = new Page<BizExampleVO>(2, 1000);
    source.setTotal(5001);
    source.add(row());
    var result = BizExampleExportAssembler.rows(source);
    assertInstanceOf(Page.class, result);
    assertEquals(5001, ((Page<?>) result).getTotal());
    assertEquals("已通过", result.getFirst().getApprovalStatus());
  }

  /** Actual XLSX cells keep long IDs/credit as text and do not interpret user text as formulas. */
  @Test
  void workbookIsPreciseAndFormulaSafe() throws Exception {
    var bytes =
        EasyExcelUtil.exportToStream(
            "fixture", BizExampleExportAssembler.rows(List.of(row())), BizExampleExportRow.class);
    try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
      var sheet = workbook.getSheetAt(0);
      assertEquals(11, sheet.getRow(0).getLastCellNum());
      var data = sheet.getRow(1);
      assertEquals(CellType.STRING, data.getCell(0).getCellType());
      assertEquals("9007199254740993", data.getCell(0).getStringCellValue());
      assertEquals("012345678901234567", data.getCell(4).getStringCellValue());
      assertEquals(CellType.STRING, data.getCell(2).getCellType());
      assertEquals("=1+1", data.getCell(2).getStringCellValue());
    }
  }

  /** Missing business rights fail before even querying supplier data or creating a report. */
  @Test
  void noPermissionDoesNotCreateTask() {
    login("bizExample:list");
    var bizExamples = mock(BizExampleAppService.class);
    var reports = mock(ReportTaskAppService.class);
    assertThrows(
        ServiceException.class,
        () ->
            new BizExampleExportAppService(
                    bizExamples, reports, mock(BizExampleFieldPermissionGate.class))
                .export(new BizExampleQueryDTO()));
    verifyNoInteractions(bizExamples, reports);
  }

  /** Over-limit results are rejected explicitly, not silently truncated into a successful file. */
  @Test
  void overLimitDoesNotCreateTask() {
    login("bizExample:list", "bizExample:query");
    var bizExamples = mock(BizExampleAppService.class);
    var reports = mock(ReportTaskAppService.class);
    var page = new Page<BizExampleVO>(1, 1);
    page.setTotal(100001);
    when(bizExamples.list(any())).thenReturn(page);
    assertThrows(
        ServiceException.class,
        () ->
            new BizExampleExportAppService(
                    bizExamples, reports, mock(BizExampleFieldPermissionGate.class))
                .export(new BizExampleQueryDTO()));
    verifyNoInteractions(reports);
    assertNull(PageHelper.getLocalPage());
  }
}
