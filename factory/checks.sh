#!/usr/bin/env bash
# LiftingHub's checks. Exit 0 only when the branch is fit to review.
#
# The gate runs this script from the main checkout with the job's worktree as
# the working directory (factory/bin/gate), so every path here is relative to
# the branch being judged, and a branch cannot change what judges it. It
# compiles, lints and unit-tests the app; it never rewrites source files.
set -euo pipefail

main="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

# A fresh worktree has no local.properties (gitignored, machine-specific), so
# take the SDK path from the main checkout when the environment doesn't have it.
if [ -z "${ANDROID_HOME:-}" ] && [ -z "${ANDROID_SDK_ROOT:-}" ] && [ -f "$main/local.properties" ]; then
  sdk_dir="$(sed -n 's/^sdk\.dir=//p' "$main/local.properties")"
  if [ -n "$sdk_dir" ]; then
    export ANDROID_HOME="$sdk_dir"
    export ANDROID_SDK_ROOT="$sdk_dir"
  fi
fi

# Reuse the main checkout's caches when they exist, so gates neither depend on
# nor pollute the default ~/.gradle and ~/.android (which a sandbox may not
# allow a build to write to at all).
if [ -z "${GRADLE_USER_HOME:-}" ] && [ -d "$main/.gradle-home" ]; then
  export GRADLE_USER_HOME="$main/.gradle-home"
fi
if [ -z "${ANDROID_USER_HOME:-}" ] && [ -d "$main/.android-home" ]; then
  export ANDROID_USER_HOME="$main/.android-home"
fi

# The sandbox has no `java` on PATH, so Gradle refuses to start. Fall back to
# a JDK installed under the user's ~/.jdks when JAVA_HOME and PATH both lack one.
if [ -z "${JAVA_HOME:-}" ] && ! command -v java >/dev/null 2>&1; then
  for jdk in "$HOME"/.jdks/*/; do
    if [ -x "$jdk/bin/java" ]; then
      export JAVA_HOME="${jdk%/}"
      export PATH="$JAVA_HOME/bin:$PATH"
      break
    fi
  done
fi

# --no-daemon plus the in-process Kotlin strategy (README, "Headless builds"):
# a gate must not leave build daemons behind after its worktree is removed.
./gradlew --no-daemon --console=plain \
  -Pkotlin.compiler.execution.strategy=in-process \
  :app:assembleDebug \
  :app:lintDebug \
  :app:testDebugUnitTest
