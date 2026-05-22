#!/usr/bin/env bash
# ----------------------------------------------------------------------------
# Maven Wrapper (Unix / Git Bash) - 轻量版
# 首次运行时自动下载 Maven 3.9.6 到 .mvn/apache-maven-3.9.6
# ----------------------------------------------------------------------------
set -e

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
MVN_VERSION="3.9.6"
MVN_HOME="$BASE_DIR/.mvn/apache-maven-$MVN_VERSION"
MVN_DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MVN_VERSION/apache-maven-$MVN_VERSION-bin.zip"

# JAVA_HOME 自动检测(Windows / Git Bash 环境)
if [ -z "$JAVA_HOME" ]; then
  ADOPTIUM_PATH="/c/Users/$USERNAME/AppData/Local/Programs/Eclipse Adoptium/jdk-21.0.11.10-hotspot"
  if [ -d "$ADOPTIUM_PATH" ]; then
    export JAVA_HOME="$ADOPTIUM_PATH"
    echo "[mvnw] JAVA_HOME 自动指向: $JAVA_HOME"
  fi
fi

if [ ! -x "$MVN_HOME/bin/mvn" ]; then
  echo "[mvnw] 首次运行,下载 Maven $MVN_VERSION..."
  mkdir -p "$BASE_DIR/.mvn"
  ZIP_FILE="$BASE_DIR/.mvn/maven.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$MVN_DOWNLOAD_URL" -o "$ZIP_FILE"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$MVN_DOWNLOAD_URL" -O "$ZIP_FILE"
  else
    echo "[mvnw] 请先安装 curl 或 wget"
    exit 1
  fi
  unzip -q "$ZIP_FILE" -d "$BASE_DIR/.mvn"
  rm "$ZIP_FILE"
  echo "[mvnw] Maven $MVN_VERSION 安装完成: $MVN_HOME"
fi

exec "$MVN_HOME/bin/mvn" "$@"
