Bingr TV Android project

This is a starter Android TV/WebView wrapper for https://bingr.st/home.
It targets older Fire TV compatibility (minSdk 23, targetSdk 28).

The app loads the website in a full-screen landscape WebView. Remote navigation
and video playback depend on the website and its embedded players supporting
Android WebView / D-pad input; these must be tested on the Fire TV device.

Build output: app/build/outputs/apk/debug/app-debug.apk
