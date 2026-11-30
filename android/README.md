# تطبيق مشهد لأندرويد

تطبيق أصلي بـ Kotlin + Jetpack Compose (لا WebView)، يقرأ كتالوج الموقع من
`/api/site` ويعرضه بواجهة عربية RTL، وفيه لوحة تحكم أصلية للمحتوى.

## ما فيه

- **البيانات** (`data/`): نماذج مطابقة لعقد الموقع (`SiteData`, `Series`,
  `EpisodeVideo`…) عبر kotlinx.serialization، و`SiteRepository` يقرأ
  `https://drama-ma.vercel.app/api/site` ويحفظ آخر نسخة محليًا للعمل دون اتصال.
- **حالة المستخدم** (`UserStore`): العملات، الحلقات المفتوحة، المفضلة، سجل
  المشاهدة وVIP — محفوظة في SharedPreferences على الجهاز.
- **شاشات الزائر** (`ui/viewer/`): الرئيسية، تفاصيل المسلسل، الاستكشاف، البحث،
  متجر العملات وVIP، صفحة قفل الحلقة (paywall)، الحساب، والمكتبة.
- **لوحة التحكم** (`admin/`): دخول بكلمة مرور الإدارة عبر
  `/api/admin/login` (كوكي `mashhad_admin`)، ثم الاستوديو، رفع حلقة، إدارة
  الحلقات (نشر/حذف)، ومنشئ الإشعارات. الحفظ عبر `/api/admin/site` إلى مسودة
  الموقع، مع زري «نشر» و«تجاهل».
- **المشغّل** (`PlayerActivity`): ExoPlayer مع ضبط المخزن المؤقت، تخزين قرصي
  700 ميغابايت، وإعادة محاولة عند انقطاع الشبكة. يسجّل موضع المشاهدة في
  `UserStore` عند الخروج من الشاشة.

## البناء

```bash
export ANDROID_HOME=/vercel/android-sdk
cd android
./gradlew assembleDebug   # الحزمة: app/build/outputs/apk/debug/app-debug.apk
```

`SITE_URL` في `app/build.gradle.kts` هو النطاق المنشور
(`https://drama-ma.vercel.app`). غيّره لإشارة التطبيق إلى نطاق آخر.

## حدود معروفة

- المدفوعات غير مفعّلة: باقات العملات وخطط VIP تجريبية وتُضاف محليًا.
- تعديلات اللوحة تُحفظ في ملفات الموقع؛ على Vercel الإنتاج نظام الملفات
  للقراءة فقط، فتثبت في المعاينة/التطوير حتى تُنقل البيانات إلى Supabase.
- قبل `assembleRelease` أضف توقيع الإصدار في `signingConfigs`.
