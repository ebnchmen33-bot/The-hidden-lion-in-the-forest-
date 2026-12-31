# خطوات تشغيل سيرفر الكاش على Cloudflare (Workers + D1)

هذا الدليل يشغّل طبقة كاش سريعة ومجانية بين موقعك `index.html` وسيرفر **Suwayomi** على Railway.

## 1. إنشاء حساب Cloudflare
- ادخل إلى `dash.cloudflare.com` وسجّل حساب مجاني.

## 2. إنشاء قاعدة البيانات D1
1. من القائمة الجانبية افتح **Storage & Databases → D1 SQL Database**.
2. اضغط **Create database** وسمّها: `thlif-manga-ss`.
3. بعد الإنشاء افتح تبويب **Console** داخل القاعدة، انسخ محتوى ملف `schema.sql` واضغط **Execute** لإنشاء الجدولين (`chapters_cache` و `pages_cache`).

## 3. إنشاء Worker ورفع الكود
1. من القائمة الجانبية افتح **Workers & Pages → Create → Create Worker**.
2. سمّيه `thlif-suwayomi-cache` واضغط **Deploy**.
3. اضغط **Edit code**، امسح الكود الافتراضي، والصق محتوى ملف `worker.js` ثم اضغط **Deploy**.

## 4. ربط قاعدة البيانات D1 مع الـ Worker
1. من صفحة الـ Worker افتح **Settings → Bindings → Add**.
2. اختر **D1 database**:
   - **Variable name**: `DB` (بالحروف الكبيرة تماماً).
   - **D1 database**: اختر `thlif-manga-ss`.
3. احفظ الإعدادات (**Deploy**).

## 5. اختبار الرابط
افتح رابط الـ Worker اللي يطلع لك (مثال: `https://thlif-suwayomi-cache.اسمك.workers.dev/health`).
إذا ظهر لك:
```json
{ "ok": true, "hasD1": true }
```
فهذا يعني إن السيرفر شغّال 100%!

## 6. ربطه بموقعك `index.html`
انسخ رابط الـ Worker وابعته لي، وأنا أربط لك `index.html` بيه مباشرة حتى يقرأ قوائم الفصول والصفحات من **D1** أولاً (بأقل من نصف ثانية) ويرجع لـ Suwayomi تلقائياً فقط عند الحاجة.
