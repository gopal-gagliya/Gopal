# ULTRON AI — Batch 1

ULTRON AI is a native Android, Jetpack Compose assistant powered by Google Gemini.

## Features in this build

- Gemini-powered AI chat
- Gemini API key stored locally with DataStore
- Gemini connection test
- Configurable AI personality and language
- Coding Lab with Gemini
- Phone Control dashboard and Accessibility setup
- Futuristic ULTRON dashboard
- Bottom navigation: Home, AI Chat, Phone, Coding, Settings

## Build in Termux

```bash
pkg update && pkg upgrade -y
pkg install openjdk-17 gradle git wget unzip zip -y

mkdir -p ~/android-sdk/cmdline-tools
cd ~/android-sdk/cmdline-tools
wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip commandlinetools-linux-11076708_latest.zip
mv cmdline-tools latest
cd ~

yes | sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"

echo 'export ANDROID_HOME=$HOME/android-sdk' >> ~/.bashrc
echo 'export ANDROID_SDK_ROOT=$ANDROID_HOME' >> ~/.bashrc
echo 'export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools' >> ~/.bashrc
source ~/.bashrc

cd ~/ULTRON-AI
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug --no-daemon
```

APK location:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Gemini API key

1. Open https://aistudio.google.com/apikey
2. Create and copy a Gemini API key.
3. Open ULTRON AI > Settings.
4. Paste the key.
5. Tap Save configuration.
6. Tap Test connection.

Never put the API key in source code, Gradle files, or terminal commands.

## Security

- API key is stored only in local Android DataStore.
- The key is sent only in the Gemini request header.
- No API key is hardcoded or logged.
- Sensitive Android automation requires explicit user permission and confirmation.
