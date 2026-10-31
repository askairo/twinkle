package com.twinkle.example;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.common.appservice.ReportTaskAppService;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import com.twinkle.example.appservice.*;
import com.twinkle.example.controller.ExampleController;
import com.twinkle.example.domain.assembler.ExampleExportAssembler;
import com.twinkle.example.domain.dto.ExampleQueryDTO;
import com.twinkle.example.domain.vo.*;
import java.io.ByteArrayInputStream;
import java.util.*;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class ExampleExportContractTest {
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
  private ExampleVO row() {
    return new ExampleVO(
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
    var queries = mock(ExampleQueryAppService.class);
    when(queries.export(any())).thenReturn("9007199254740993");
    var controller = new ExampleController(queries, mock(ExampleAppService.class));
    var response = controller.export(new ExampleQueryDTO());
    assertEquals("9007199254740993", response.getData());
    assertEquals("导出任务已创建", response.getMsg());
  }

  /** Frozen query cannot change when a request's mutable dates or input object change later. */
  @Test
  void querySnapshotIsIndependent() {
    var query = new ExampleQueryDTO();
    query.setKeyword("applied");
    query.setStatus("approved");
    query.setCreatedFrom(new Date(1000));
    var copy = ExampleExportAssembler.snapshot(query);
    query.setKeyword("changed");
    query.getCreatedFrom().setTime(2000);
    assertEquals("applied", copy.getKeyword());
    assertEquals(1000, copy.getCreatedFrom().getTime());
  }

  /** The report path must preserve total during count-only and page queries. */
  @Test
  void rowConversionRetainsPageTotal() {
    var source = new Page<ExampleVO>(2, 1000);
    source.setTotal(5001);
    source.add(row());
    var result = ExampleExportAssembler.rows(source);
    assertInstanceOf(Page.class, result);
    assertEquals(5001, ((Page<?>) result).getTotal());
    assertEquals("已通过", result.getFirst().getApprovalStatus());
  }

  /** Actual XLSX cells keep long IDs/credit as text and do not interpret user text as formulas. */
  @Test
  void workbookIsPreciseAndFormulaSafe() throws Exception {
    var bytes =
        EasyExcelUtil.exportToStream(
            "fixture", ExampleExportAssembler.rows(List.of(row())), ExampleExportRow.class);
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
    login("example:list");
    var reports = mock(ReportTaskAppService.class);
    var service =
        new ExampleQueryAppService(
            mock(com.twinkle.example.service.ExampleService.class),
            mock(com.twinkle.activiti.appservice.WorkflowParticipationAppService.class),
            mock(com.twinkle.activiti.appservice.WorkItemFactAppService.class),
            mock(com.twinkle.common.appservice.CommonAttachmentReferenceAppService.class),
            reports,
            mock(org.springframework.beans.factory.ObjectProvider.class));
    assertThrows(ServiceException.class, () -> service.export(new ExampleQueryDTO()));
    verifyNoInteractions(reports);
  }

  /** Over-limit results are rejected explicitly, not silently truncated into a successful file. */
  @Test
  void overLimitDoesNotCreateTask() {
    login("example:list", "example:query");
    var reports = mock(ReportTaskAppService.class);
    var service =
        spy(
            new ExampleQueryAppService(
                mock(com.twinkle.example.service.ExampleService.class),
                mock(com.twinkle.activiti.appservice.WorkflowParticipationAppService.class),
                mock(com.twinkle.activiti.appservice.WorkItemFactAppService.class),
                mock(com.twinkle.common.appservice.CommonAttachmentReferenceAppService.class),
                reports,
                mock(org.springframework.beans.factory.ObjectProvider.class)));
    var page = new Page<ExampleVO>(1, 1);
    page.setTotal(100001);
    doReturn(page).when(service).list(any());
    assertThrows(ServiceException.class, () -> service.export(new ExampleQueryDTO()));
    verifyNoInteractions(reports);
    assertNull(PageHelper.getLocalPage());
  }
}
