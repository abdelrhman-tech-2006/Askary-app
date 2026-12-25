# المساهمة في تطوير تطبيق أذكاري (Contributing to Azkary App)

نرحب بجميع المساهمات من المطورين لتحسين تطبيق **أذكاري**! سواءً كانت المساهمة إصلاح خطأ برمجي (Bug Fix)، إضافة ميزة جديدة، تحسين التصميم، أو تحسين التوثيق.

---

## 🛠️ خطوات المساهمة (How to Contribute)

1. **عمل Fork للمشروع**:
   اضغط على زر **Fork** في أعلى صفحة المستودع على GitHub لإنشاء نسخة خاصة بك.

2. **استنساخ المشروع (Clone)**:
   ```bash
   git clone https://github.com/abdelrhman-tech-2006/Askary-app.git
   cd Askary-app
   ```

3. **إنشاء فرع جديد (Create a Branch)**:
   ```bash
   git checkout -b feature/your-feature-name
   ```
   *(أو `fix/bug-name` في حال إصلاح مشكلة)*

4. **تنفيذ التعديلات والالتزام بمعايير الكود**:
   - استخدم **Kotlin** و **Jetpack Compose** مع **Material 3**.
   - تأكد من الحفاظ على صحة النصوص الشرعية والآيات القرآنية ومصادر الأحاديث.
   - حافظ على دعم اللغة العربية واتجاه RTL.

5. **تشغيل الاختبارات (Run Tests)**:
   تأكد من نجاح جميع الاختبارات قبل رفع تعديلاتك:
   ```bash
   .\gradlew.bat test
   ```

6. **عمل Commit و Push**:
   ```bash
   git add .
   git commit -m "feat: add short description of your change"
   git push origin feature/your-feature-name
   ```

7. **فتح Pull Request**:
   افتح **Pull Request** على المستودع الرئيسي واشرح التعديلات التي قمت بها.

---

## 🐛 الإبلاغ عن المشاكل أو اقتراح ميزات
يمكنك فتح **Issue** جديد من تبويب Issues لوصف أي مشكلة واجهتك أو اقتراح ميزة جديدة.
