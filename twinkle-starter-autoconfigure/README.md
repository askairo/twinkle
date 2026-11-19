# twinkle-starter-autoconfigure (in-repo copy)

Out-of-reactor transitional tree. Kept on disk for later extract; not an app reactor module. Runtime autoconfigure for admin comes from the platform aggregate starter (lean HTTP).

Phase 3 removed in-tree `com.twinkle.common.*` FQCN copies (including the filter quartet that differed in blob SHA from product common). When this tree is built with `-f`, it depends on `com.twinkle.platform:twinkle-common` plus product residual `com.twinkle:twinkle-common` (email only). Do not reverse-depend from framework/common onto this module.

See `docs/platform-foundation-consume.md`.

card:feat-platform-foundation-delete-copies  
impl:cursor
