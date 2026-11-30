# تطبيق مشهد لأندرويد (ExoPlayer)

غلاف أصلي لواجهة الموقع مع مشغّل ExoPlayer للحلقات.

## ما فيه

- `MainActivity`: WebView يفتح رابط الموقع.
  - أثناء التحميل تظهر شاشة انتظار، ولا تبقى الشاشة سوداء أبدًا.
  - إن كان `SITE_URL` فارغًا أو فشل التحميل أو تجاوز 15 ثانية، تظهر شاشة فيها حقل
    لإدخال الرابط؛ يُحفظ في `SharedPreferences` ويُفتح تلقائيًا في كل تشغيل لاحق.
  - إعادة المحاولة تلقائيًا عند عودة الشبكة.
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

```bash
export ANDROID_HOME=$HOME/android-sdk
export PATH=$HOME/gradle-8.9/bin:$PATH
cd android
gradle assembleDebug   # الحزمة: app/build/outputs/apk/debug/app-debug.apk
```

## رابط الموقع

`SITE_URL` في `app/build.gradle.kts` مضبوط على النطاق المنشور
(`https://drama-ma.vercel.app`) فيفتح التطبيق الموقع مباشرة. إن أردت تركه فارغًا
ليطلب الرابط مرة واحدة ويحفظه، أفرغ `buildConfigField` ثم أعد البناء.

قبل `assembleRelease` أضف توقيع الإصدار في `signingConfigs`.
