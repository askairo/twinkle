# HTTP client trial artifact

The trial artifact is `com.twinkle.platform:twinkle-http-client:0.0.1-t0trial.2` in the private GitHub Packages Maven registry at `https://maven.pkg.github.com/askairo/twinkle`. The module POM links the package to `askairo/twinkle`; no credential is stored in this repository.

## Publishing

`.github/workflows/publish-http-client-trial.yml` is manually dispatched and runs only when the selected ref is the repository default branch. Before Maven deploy runs, it verifies the exact group, artifact, version, and registry URL. It deploys the module POM directly, not the root reactor, and grants the job only `contents: read` and `packages: write`.

The workflow must first be merged to the default branch before it can be dispatched there. Version `0.0.1-t0trial.2` was successfully published by run `42605610589` and remains private. This is a Maven repository-scoped package. The fixed `.2` version is a one-time trial coordinate; GitHub Packages does not permit replacing an existing version, so any later artifact requires a new version.

## Private consumers

A consumer needs the repository configured as a Maven repository and a credential whose server ID matches `github`. A GitHub Actions workflow in this same repository can use `GITHUB_TOKEN` with `packages: read`; main consumer run `42610830602` verified access. A different private repository must use a classic GitHub PAT with `read:packages`, stored as an Actions secret in that repository. Developers use a classic PAT with `read:packages` in ignored local Maven settings. Maven packages use repository-scoped permissions; access cannot be granted to a consuming repository separately for this package. No PAT or settings file belongs in source control.
