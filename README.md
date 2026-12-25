# تطبيق أذكاري (Azkary App) - Android Application

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
![Platform: Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg)
![Language: Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg)
![UI: Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg)

تطبيق إسلامي حديث ومتكامل للأذكار والأدعية اليومية والمسبحة الإلكترونية وقراءة السور القرآنية المباركة، مصمم خصيصاً لهواتف أندرويد باستخدام **Kotlin** و **Jetpack Compose** و **Material 3**.

---

## 📸 لقطات الشاشة (Screenshots)

> لكي تظهر الصور هنا على GitHub، التقط 4 صور من التطبيق وضعها في مجلد [`screenshots/`](screenshots/README.md) بالأسماء التالية:

| الشاشة الرئيسية | الأذكار | السور القرآنية | المسبحة الإلكترونية |
| :---: | :---: | :---: | :---: |
| ![Home](screenshots/home.png) | ![Adhkar](screenshots/adhkar.png) | ![Surah](screenshots/surah.png) | ![Tasbeeh](screenshots/tasbeeh.png) |

---

## 🌟 مميزات التطبيق (Features)

1. **أذكار الصباح والمساء كاملة**:
   - نصوص مضبوطة بالشكل التام (التشكيل الكامل).
   - توضيح فضيلة كل ذكر ومصدره من كتب الحديث النبوي الشريف (صحيح البخاري، صحيح مسلم، سنن أبي داود، الترمذي، النسائي).
   - عداد تفاعلي لكل ذكر مع اهتزاز لمسي (Haptic feedback) عند اكتمال العدد المطلوب.
2. **أذكار الصلوات والنوم والاستيقاظ**:
   - أذكار ما بعد السلام من الصلاة المفروضة متضمنة آية الكرسي والتسبيح.
   - أذكار النوم والسكينة، وأذكار الاستيقاظ والحمد.
3. **أذكار المسجد والوضوء وأدعية قرآنية ونبوية**:
   - أدعية دخول وخروج المسجد، أدعية الوضوء، وجوامع الدعاء من كتاب الله وسنة رسوله ﷺ.
4. **المسبحة الإلكترونية الذكية (Digital Tasbeeh)**:
   - عداد دائري تفاعلي مع نبضات لمسية وصوتية.
   - اختيار وتخصيص صيغ الذكر (سبحان الله، الحمد لله، الله أكبر، لا إله إلا الله، أستغفر الله...).
   - إمكانية اختيار الهدف (33، 100، 1000).
   - عداد إجمالي لجميع التسبيحات في سجل المستخدم.
5. **البحث الفوري الشامل**:
   - بحث لحظي وسريع داخل جميع نصوص وفضائل الأذكار مع دعم التصفية المباشرة.
6. **المفضلة وقائمة القراءة السريعة**:
   - حفظ الأذكار المفضلة للوصول إليها بنقرة واحدة.
7. **إعدادات الخط والمظهر**:
   - تكبير وتصغير حجم الخط بما يناسب كبار السن وراحة العينين.
   - دعم الوضع الليلي الكامل (Dark Mode).
   - التحكم في تشغيل أو إيقاف الاهتزاز والصوت.
8. **يعمل بدون إنترنت تماماً (100% Offline)**:
   - جميع البيانات والنصوص والعدادات مخزنة محلياً على جهاز المستخدم دون أي حاجة للاتصال بالإنترنت، وبدون إعلانات، وبأعلى معايير الخصوصية.

---

## 🛠️ البنية التقنية (Tech Stack)

- **Language**: Kotlin 1.9.23
- **UI Framework**: Jetpack Compose (BOM 2024.03.00) + Material 3
- **Architecture**: Clean Architecture / Repository Pattern
- **Persistence**: SharedPreferences with AndroidX
- **Min SDK**: Android 7.0 (API 24)
- **Target SDK**: Android 14 (API 34)

---

## 🚀 أوامر البناء والاختبار (Build & Test Commands)

### 1. تشغيل الاختبارات المؤتمتة (Run Tests):
```bash
.\gradlew.bat test
```

### 2. بناء نسخة الـ APK للتجربة (Build Debug APK):
```bash
.\gradlew.bat assembleDebug
```
مسار الملف الناتج:
`app\build\outputs\apk\debug\app-debug.apk`

### 3. بناء نسخة الـ APK النهائية (Build Release APK):
```bash
.\gradlew.bat assembleRelease
```

---

## 📲 طريقة التثبيت على هاتف أندرويد (Installation Guide)

1. **عبر كابل USB أو نقل الملف**:
   - انقل ملف `app-debug.apk` إلى هاتفك (عبر كابل USB أو إرساله لنفسك على Telegram / Google Drive / WhatsApp).
   - افتح تطبيق "مدير الملفات" (Files) على الهاتف وانقر على ملف الـ APK.
   - إذا ظهر تنبيه "تثبيت تطبيقات غير معروفة" (Install Unknown Apps)، فعّل خيار السماح بالتثبيت لهذا المصدر.
   - اضغط "تثبيت" (Install) ثم "فتح" (Open).

2. **عبر أمر ADB مباشرة** (إذا كان الهاتف متصلاً بالكمبيوتر ومفعل عليه وضع تصحيح أخطاء USB):
```bash
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

---

## 🤝 المساهمة (Contributing)

نرحب بمساهمات المطورين! يرجى الاطلاع على ملف [CONTRIBUTING.md](CONTRIBUTING.md) لمعرفة خطوات الـ Fork وإنشاء الفروع ورفع الـ Pull Requests.

---

## 📄 الترخيص (License)

هذا المشروع مرخص تحت رخصة **MIT** — راجع ملف [LICENSE](LICENSE) لمزيد من التفاصيل.
