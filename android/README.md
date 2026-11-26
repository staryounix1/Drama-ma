# تطبيق مشهد لأندرويد (ExoPlayer)

غلاف أصلي لواجهة الموقع مع مشغّل ExoPlayer للحلقات.

## ما فيه

- `MainActivity`: WebView يفتح `SITE_URL`، ويعرض صفحة "لا يوجد اتصال" مع إعادة محاولة تلقائية.
- `NativeBridge`: جسر `window.MashhadNative` الذي يستدعيه مشغّل الويب
  (`src/lib/native-player.ts`). يقبل فقط روابط https بامتداد فيديو معروف.
- `PlayerActivity`: ExoPlayer مع:
  - ضبط المخزن المؤقت: 30 ثانية كحد أدنى، 60 كحد أقصى، بدء التشغيل بعد 1.5 ثانية،
    وبعد إعادة التخزين 3 ثوانٍ (`DefaultLoadControl`).
  - تخزين مؤقت على القرص بحد 700 ميغابايت مع إخلاء LRU (`PlayerCache`)، فيعمل
    المحتوى المشاهَد سابقًا دون اتصال.
  - إعادة محاولة تصاعدية (1s, 2s, 4s) حتى 3 مرات عند أخطاء الشبكة، واستئناف
    تلقائي عند عودة الاتصال (`ConnectivityManager`).
- `EpisodePrefetch`: تحميل مسبق صامت للحلقة التالية في الذاكرة نفسها.

## البناء

المشروع لم يُبنَ في مساحة العمل هذه لأن تنزيل Android SDK يحتاج شبكة إلى
`dl.google.com` و`maven.google.com` ولم يُمنح الإذن.

على جهاز فيه Android Studio (أو SDK + Gradle 8.9):

```bash
cd android
gradle wrapper            # مرة واحدة لإنشاء gradlew إن لم يوجد
./gradlew assembleDebug   # الحزمة: app/build/outputs/apk/debug/app-debug.apk
```

قبل البناء غيّر `SITE_URL` في `app/build.gradle.kts` إلى نطاق الموقع المنشور،
وأضف توقيع الإصدار في `signingConfigs` قبل `assembleRelease`.
