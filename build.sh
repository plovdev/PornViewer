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
  clang++ -std=c++17 -O2 -Wl,-export_dynamic -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/darwin" -framework Cocoa -ldl -lpthread launcher/mac/splash.mm launcher/mac/launcher.cpp -o build/PornViewer
  strip -x build/PornViewer
  codesign --force --sign "PlovDev-signature" --identifier "com.plovdev.pornviewer.PornViewer" build/PornViewer
fi