#!/bin/sh
# Gradle Wrapper: adicione o gradle/wrapper/gradle-wrapper.jar oficial.
APP_HOME="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
if [ ! -f "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" ]; then
  echo "Arquivo oficial gradle/wrapper/gradle-wrapper.jar ausente. Veja CONFIGURACAO_FIREBASE.md" >&2
  exit 1
fi
if [ -n "$JAVA_HOME" ]; then JAVACMD="$JAVA_HOME/bin/java"; else JAVACMD="java"; fi
exec "$JAVACMD" -cp "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
