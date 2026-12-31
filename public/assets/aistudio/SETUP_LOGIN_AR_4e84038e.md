# تفعيل تسجيل الدخول أونلاين للكل (خطوتين فقط)

## 1. حدّث قاعدة البيانات D1
1. افتح حسابك في `dash.cloudflare.com`.
2. ادخل **Storage & Databases → D1 SQL Database → `thlif-manga-ss`**.
3. افتح تبويب **Console**.
4. انسخ محتوى ملف `schema.sql` بالكامل، الصقه واضغط **Execute**.
   (لا يمسح أي بيانات قديمة — فقط يضيف جداول `users` و `sessions` و `user_data`).

## 2. حدّث كود الـ Worker
1. من القائمة الجانبية ادخل **Workers & Pages → `thlif-suwayomi-cache`**.
2. اضغط **Edit code**.
3. امسح الكود القديم، الصق محتوى ملف `worker.js` الجديد، ثم اضغط **Deploy**.

## 3. اختبر الرابط
افتح رابط الـ Worker مع `/health`:
`https://twilight-truth-ca4bthlif-suwayomi-cache.ebnchmen33.workers.dev/health`

إذا طلع لك:
```json
{ "ok": true, "hasD1": true, "auth": true }
```
فهذا يعني إن تسجيل الدخول أونلاين شغّال 100%!

## 4. ارفع `index.html` الجديد
ارفع ملف `index.html` الجديد لموقعك — راح يطلع زر **دخول** فوق بالشريط العلوي للكل، وكل حساب ينحفظ أونلاين وتنحفظ مكتبته وتقدّمه بالقراءة عبر أي جهاز.
