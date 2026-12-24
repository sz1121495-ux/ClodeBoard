#!/bin/sh
# Ubuntu: sudo apt install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 openjdk-17-jdk-headless
set -e
cd "$(dirname "$0")"
J=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
rm -rf build && mkdir -p build/obj
javac -encoding utf8 -nowarn --release 8 -cp "$J" -d build/obj src/my/kb/*.java
dalvik-exchange --dex --output=build/classes.dex build/obj
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$J" -F build/unsigned.apk
(cd build && aapt add unsigned.apk classes.dex >/dev/null)
zipalign -f 4 build/unsigned.apk build/aligned.apk
# Ключ создаётся один раз. Не выкладывай его в репозиторий.
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias k -keyalg RSA -validity 10000 -dname CN=clodeboard
apksigner sign --ks debug.keystore --ks-pass pass:android --out build/clodeBoard.apk build/aligned.apk
echo "Готово: build/clodeBoard.apk"
