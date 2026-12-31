# Releasing Vulqon

Vulqon uses Semantic Versioning. Development builds use `-SNAPSHOT`; a release
is created by pushing a `vMAJOR.MINOR.PATCH` tag. The release workflow derives
the Maven version from the tag, runs the full Maven `deploy` lifecycle (including
tests and artifact signing), and publishes the parent POM and `vulqon-core` to
Maven Central. The published parent coordinate is
`io.github.timzten:vulqon-parent`; the release reactor is explicitly limited to
`vulqon-core` and its required upstream projects, so the example module is never
deployed.

## One-time setup

1. Claim and verify the `io.github.timzten` namespace in the
   [Sonatype Central Portal](https://central.sonatype.com/). This confirms
   ownership through the GitHub account or repository.
2. Generate a Central Portal user token. Add the token's username and password
   to the GitHub repository's **Settings > Secrets and variables > Actions**:
   `CENTRAL_TOKEN_USERNAME` and `CENTRAL_TOKEN_PASSWORD`.
3. Create an ASCII-armored GPG signing key with a passphrase. Publish its public
   key to a public keyserver and add the complete private-key export and its
   passphrase as `MAVEN_GPG_PRIVATE_KEY` and `MAVEN_GPG_PASSPHRASE` GitHub
   Actions secrets. Never commit the private key or token to the repository.
4. Ensure GitHub Actions is enabled for the repository and that tag pushes can
   start workflows.

## Publishing a version

After merging the changes intended for the release to `main`, create and push a
SemVer tag:

```shell
git tag v0.1.11
git push origin v0.1.11
```

The workflow rejects tags that do not match `vMAJOR.MINOR.PATCH`. It changes
the project and module versions in the temporary CI checkout, verifies and
signs the reactor, then submits it to Central with automatic publication
enabled. Check the **Actions** tab for the result. Published Maven Central
versions are immutable; use a new version for corrections.

For local development, the normal verification command is:

```shell
mvn --batch-mode --no-transfer-progress verify
```
