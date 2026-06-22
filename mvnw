#!/bin/sh
# Maven Wrapper startup script for UN*X

set -e

# Find project base directory
MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$(cd "$(dirname "$0")" && pwd)}"
export MAVEN_PROJECTBASEDIR

MAVEN_WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

# Determine Maven command
if [ -r "$MAVEN_WRAPPER_JAR" ]; then
    MAVEN_CMD="java $MAVEN_OPTS -jar $MAVEN_WRAPPER_JAR"
else
    if [ -r "$MAVEN_WRAPPER_PROPERTIES" ]; then
        DOWNLOAD_URL=$(grep 'distributionUrl' "$MAVEN_WRAPPER_PROPERTIES" | cut -d'=' -f2-)
    fi
    DOWNLOAD_URL="${DOWNLOAD_URL:-https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip}"

    MAVEN_HOME="$HOME/.m2/wrapper/dists/apache-maven-3.9.6"
    if [ ! -d "$MAVEN_HOME" ]; then
        echo "Downloading Maven distribution..."
        mkdir -p "$MAVEN_HOME"
        if command -v curl > /dev/null 2>&1; then
            curl -fsSL "$DOWNLOAD_URL" -o "$MAVEN_HOME/maven.zip"
        elif command -v wget > /dev/null 2>&1; then
            wget -q "$DOWNLOAD_URL" -O "$MAVEN_HOME/maven.zip"
        else
            echo "Error: curl or wget is required to download Maven" >&2
            exit 1
        fi
        (cd "$MAVEN_HOME" && unzip -q maven.zip && mv apache-maven-3.9.6/* . && rm -rf apache-maven-3.9.6 maven.zip)
    fi
    MAVEN_CMD="$MAVEN_HOME/bin/mvn"
fi

exec $MAVEN_CMD "$@"
