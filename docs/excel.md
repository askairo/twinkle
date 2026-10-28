# Excel model and conversion contracts

Twinkle uses EasyExcel. Legacy POI `ExcelUtil` / `@Excel` / `@Excels` are removed; the POI dependencies required by EasyExcel and binary workbook verification remain.

## Explicit columns

All project models/templates with `@ExcelProperty` also use `@ExcelIgnoreUnannotated`. JSON write-only annotations do not protect Excel exports. Password/history, internal roles/objects and inherited audit fields must not become implicit columns. Use an explicit ExportVO/ImportDTO rather than exposing an arbitrary Entity.

- String IDs and credit codes remain text. User text must never be promoted to a spreadsheet formula.
- Date/LocalDate/LocalDateTime output uses explicit Excel date formatting.
- `ReadConverterExpConverter` supports textual labels/codes and numeric input cells; unknown string values remain available to business validation.
- `IntegerReadConverterExpConverter` rejects malformed non-integer values instead of silently converting them to null. Literal multi-value separators preserve empty segments.
- Named `DictConverter` supports reverse import as well as export, consults the authoritative dictionary cache rather than retaining a forever-stale private label map, and rejects duplicate labels when decoding.
- `IntegerDictConverter` is the typed named-dictionary adapter for Integer fields. Other numeric dictionary types are not certified; representative templates leave their native values rather than attaching a String-only converter.

## Resource ownership

`EasyExcelUtil.importExcel` owns and closes the upload stream on success/failure. The helper that writes to a caller-provided OutputStream finalizes its ExcelWriter without closing the caller's stream. Provider-specific multipart paths are optional and do not imply MinIO compatibility; async reports use the generic path described in [export-center.md](export-center.md).

## Evidence boundaries

Unit tests create and read real in-memory XLSX bytes for user-field whitelisting, text/integer/named dictionaries, updates/ambiguity, empty segments, dates and resource ownership. Business-specific Excel models use explicit column whitelists. The retired code-generation templates are no longer runtime resources or test targets. These tests are not certification of every numeric dictionary type, large-file workload, platform or optional cloud provider.
