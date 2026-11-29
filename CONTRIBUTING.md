# Contributing

Use JDK 25 and Python 3. Run `python3 build.py` before submitting a code change; it builds the JAR and executes the lookup, cache, settings and bounds checks.

For the optional Gradle build, set `DISPLAY_MODEL_OPTIMIZER_PYTHON` to the Python executable if it is installed under a different command.

For bugs, include exact versions and a small reproduction case. Performance reports are most useful when recorded in the same location with the same camera position, model count, resource pack and graphics settings.

Rendering changes should preserve draw order, lighting and per-entity state. Keep frame caches scoped to a frame, avoid retaining world entities globally, and leave models visible when their bounds cannot be established safely.

Describe the behavior changed by a pull request and the validation performed. Keep generated dependencies, logs, local configs and build output out of commits.

The original work uses MIT and the fork changes use GPL-3.0-only. Describe material use of generative AI in a contribution so reviewers can understand its origin. [License terms](LICENSE)

## Publishing a stable release

1. For a new release, update the version in `src/main/resources/fabric.mod.json` and record the changes in [CHANGELOG.md](CHANGELOG.md). Keep the primary Minecraft suffix in the manifest. The two port builds derive their own suffixes from it.
2. Run the [primary build and renderer checks](docs/TESTING.md) and the [port builds and checks](ports/README.md) on the release commit. If using GitHub Actions artifacts, take all three from runs on that same commit.
3. Select the three production JARs whose names match the manifest version and the Minecraft targets. Generate a SHA-256 file for each JAR and check each manifest for the matching version and Minecraft dependency.
4. Create one GitHub release tagged `v<version>` without the Minecraft suffix, targeting the verified commit. Attach the three JARs and three checksums, publish it as stable, and mark it as latest. Confirm the [download page](https://github.com/gasada-dev/display-model-optimizer/releases/latest) offers all three JARs.
