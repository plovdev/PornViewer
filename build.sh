#!/usr/bin/env bash
set -e

SKIP_JAVA=false
SKIP_NATIVE=false

for arg in "$@"; do
    case "$arg" in
        --skip-java)
            SKIP_JAVA=true
            ;;
        --skip-native)
            SKIP_NATIVE=true
            ;;
        *)
            echo "Unknown flag"
            exit 1
            ;;
    esac
done

if [ "$SKIP_JAVA" = false ]; then
  mvn clean package dependency:copy-dependencies -Dmaven.test.skip=true

  find . -path "*/target/*.jar" ! -name "original-*.jar" ! -name "*-shaded.jar" -exec cp {} ./build/mods/ \;
  rm -f ./build/mods/javafx-base-20.0.2.jar \
        ./build/mods/javafx-controls-20.0.2.jar \
        ./build/mods/javafx-fxml-20.0.2.jar \
        ./build/mods/javafx-graphics-20.0.2.jar \
        ./build/mods/javafx-media-20.0.2.jar
fi

if [ "$SKIP_NATIVE" = false ]; then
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
fi