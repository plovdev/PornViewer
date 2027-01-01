#!/bin/bash

set -e
set -euo pipefail

BUILD_JRE=false
SKIP_JAVA=false
SKIP_NATIVE=false
RUN_AFTER=false

for arg in "$@"; do
    case "$arg" in
        --build-jre)
            BUILD_JRE=true
            ;;
        --skip-java)
            SKIP_JAVA=true
            ;;
        --skip-native)
            SKIP_NATIVE=true
            ;;
        -ra)
            RUN_AFTER=true
            ;;
        *)
            echo "Unknown flag"
            exit 1
            ;;
    esac
done

echo "Start building project..."

if [ "$BUILD_JRE" = true ]; then
  echo "Creating pornviewer runtime..."

  rm -rf build/pornviewer-runtime
  jlink --add-modules java.base,java.desktop,java.naming,java.net.http,java.scripting,java.sql,jdk.httpserver,jdk.jfr,jdk.unsupported,jdk.crypto.ec,jdk.management.agent,java.xml.crypto,java.sql.rowset \
        --strip-debug \
        --no-header-files \
        --no-man-pages \
        --compress=zip-9 \
        --output build/pornviewer-runtime
  rm -rf build/pornviewer-runtime/legal
  du -sh build/pornviewer-runtime
  find build/pornviewer-runtime -type f \( -name "*.dylib" -o -perm +111 \) -exec codesign --force --sign "PlovDev-signature" {} + 2>/dev/null
  echo "PornViewer runtime created successfully"
fi

if [ "$SKIP_JAVA" = false ]; then
  echo "Packing jar modules..."
  mvn -ntp -q clean package dependency:copy-dependencies -Dmaven.test.skip=true

  find . -path "*/target/*.jar" ! -name "original-*.jar" ! -name "*-shaded.jar" -exec cp {} ./build/mods/ \;
  rm -f ./build/mods/javafx-base-20.0.2.jar \
        ./build/mods/javafx-controls-20.0.2.jar \
        ./build/mods/javafx-fxml-20.0.2.jar \
        ./build/mods/javafx-graphics-20.0.2.jar \
        ./build/mods/javafx-media-20.0.2.jar
  echo "Java modules packad"
fi

if [ "$SKIP_NATIVE" = false ]; then
  echo "Building native launcher..."
  xxd -i app/src/main/resources/splashscreen-2.png > launcher/splash_data.h

  clang++ -dynamiclib -std=c++17 -O2 -fobjc-arc \
    -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/darwin" \
    -install_name @rpath/liblauncher.dylib \
    -framework Cocoa \
    launcher/mac/splash.mm launcher/mac/auth.mm -o build/liblauncher.dylib

  clang++ -std=c++17 -O2 \
    -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/darwin" \
    -Lbuild -llauncher -Wl,-rpath,@executable_path \
    -ldl -lpthread \
    launcher/mac/launcher.cpp -o build/PornViewer

  strip -x build/liblauncher.dylib
  strip -x build/PornViewer

  codesign --force --sign "PlovDev-signature" --identifier "com.plovdev.pornviewer.launcher" build/liblauncher.dylib
  codesign --force --sign "PlovDev-signature" --identifier "com.plovdev.pornviewer.PornViewer" build/PornViewer
  echo "Native launcher builded"
fi

if [ "$RUN_AFTER" = true ]; then
  echo "Executing builded PornViewer..."
  build/PornViewer
fi

echo "Project builded successfully"