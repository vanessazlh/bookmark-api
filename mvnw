#!/bin/sh
# Maven Wrapper script
# This script downloads and runs the Maven wrapper jar if not present

set -e

MAVEN_WRAPPER_JAR=".mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES=".mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$MAVEN_WRAPPER_JAR" ]; then
    echo "Downloading Maven Wrapper..."
    if command -v wget > /dev/null; then
        WRAPPER_URL=$(grep 'wrapperUrl' "$MAVEN_WRAPPER_PROPERTIES" | cut -d'=' -f2-)
        wget -q -O "$MAVEN_WRAPPER_JAR" "$WRAPPER_URL"
    elif command -v curl > /dev/null; then
        WRAPPER_URL=$(grep 'wrapperUrl' "$MAVEN_WRAPPER_PROPERTIES" | cut -d'=' -f2-)
        curl -sL -o "$MAVEN_WRAPPER_JAR" "$WRAPPER_URL"
    else
        echo "Error: wget or curl is required to download Maven wrapper"
        exit 1
    fi
fi

DIST_URL=$(grep 'distributionUrl' "$MAVEN_WRAPPER_PROPERTIES" | cut -d'=' -f2-)
MAVEN_HOME="$HOME/.m2/wrapper/dists/$(basename "$DIST_URL" .zip)"

if [ ! -d "$MAVEN_HOME" ]; then
    echo "Installing Maven..."
    mkdir -p "$MAVEN_HOME"
    if command -v wget > /dev/null; then
        wget -q -O /tmp/maven.zip "$DIST_URL"
    else
        curl -sL -o /tmp/maven.zip "$DIST_URL"
    fi
    unzip -q /tmp/maven.zip -d "$MAVEN_HOME"
    rm /tmp/maven.zip
fi

MVN_CMD=$(find "$MAVEN_HOME" -name "mvn" -type f | head -1)
exec "$MVN_CMD" "$@"
