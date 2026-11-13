# twinkle-starter-autoconfigure (in-repo copy)

Phase 3 extract source. Kept on disk; not a reactor module for the app consume path. Runtime autoconfigure comes from the platform aggregate starter.

Do not reverse-depend from `twinkle-common` onto this module (protects #9). The #10 leftover (`RepeatedlyRequestWrapper` / `EscapeUtil` vs framework `com.twinkle.common.*` imports) is a structure-first card — not fixed here by adding a framework → starter edge.

See `docs/platform-foundation-consume.md`.

card:feat-platform-foundation-migrate-consume  
impl:cursor
