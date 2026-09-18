#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

if [[ -z "${JAVA_HOME:-}" ]]; then
  for j in /usr/lib/jvm/java-21-openjdk-amd64 /usr/lib/jvm/java-17-openjdk-amd64; do
    if [[ -d "$j" ]]; then export JAVA_HOME="$j"; break; fi
  done
fi
[[ -n "${JAVA_HOME:-}" ]] && export PATH="$JAVA_HOME/bin:$PATH"

if [[ ! -f local.properties ]]; then
  if [[ -d "$HOME/Android/Sdk" ]]; then
    printf 'sdk.dir=%s\n' "$HOME/Android/Sdk" > local.properties
  elif [[ -n "${ANDROID_HOME:-}" ]]; then
    printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
  fi
fi

GRADLE=""
if [[ -x "$ROOT/gradlew" ]]; then
  GRADLE="$ROOT/gradlew"
elif command -v gradle >/dev/null 2>&1 && gradle --version 2>/dev/null | grep -q 'Gradle 9.6'; then
  GRADLE="$(command -v gradle)"
else
  GRADLE="$(find "$HOME" -type f -path '*/gradle-9.6.0/bin/gradle' -perm -u+x 2>/dev/null | head -n1 || true)"
fi

if [[ -z "$GRADLE" ]]; then
  echo "Gradle 9.6.0 not found. Install or point to an existing Gradle 9.6 binary." >&2
  exit 1
fi

echo "Using Java: $(java -version 2>&1 | head -n1)"
echo "Using Gradle: $GRADLE"
exec "$GRADLE" "${@:-:app:assembleDebug}"
