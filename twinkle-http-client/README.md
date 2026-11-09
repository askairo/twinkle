# HTTP client trial artifact

The trial artifact is `com.twinkle.platform:twinkle-http-client:0.0.1-t0trial.2` in the private GitHub Packages Maven registry at `https://maven.pkg.github.com/askairo/twinkle`. The module POM links the package to `askairo/twinkle`; no credential is stored in this repository.

## Publishing

`.github/workflows/publish-http-client-trial.yml` is manually dispatched and runs only when the selected ref is the repository default branch. Before Maven deploy runs, it verifies the exact group, artifact, version, and registry URL. It deploys the module POM directly, not the root reactor, and grants the job only `contents: read` and `packages: write`.

The workflow must first be merged to the default branch before it can be dispatched there. No package has been published by this change. The fixed `.2` version is a one-time trial coordinate; GitHub Packages does not permit replacing an existing version, so any later artifact requires a new version.

## Private consumers

A consumer needs the repository configured as a Maven repository and a credential whose server ID matches `github`. Developers need a classic GitHub PAT with package read access in their uncommitted local Maven settings; GitHub Actions consumers need `packages: read` on `GITHUB_TOKEN`. The package must also grant the consuming repository access. No PAT or settings file belongs in source control.
