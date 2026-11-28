# راهنمای ساخت، امضا و انتشار عمومی اپلیکیشن IROX گزارش روزانه

این پروژه بهصورت کامل برای ساخت **Release APK امضاشده** و انتشار در **GitHub Releases** آماده شده است تا کاربران بتوانند بدون نیاز به کابل USB یا کامپیوتر، مستقیماً از طریق مرورگر گوشی برنامه را دانلود و نصب کنند.

---

## ۱. ساخت کلید امضای دائمی (فقط یک بار)

پیکربندی `app/build.gradle.kts` طوری تنظیم شده که از نام مستعار **`upload`** و متغیرهای محیطی زیر استفاده کند:
- `KEYSTORE_PATH` (مسیر پیش‌فرض: `my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`

برای ساخت فایل کلید امضا روی سیستم خودتان (یا در Cloud Shell) دستور زیر را اجرا کنید:

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

> **مهم:** فایل `my-upload-key.jks` و رمزهای آن را در جای امن نگهداری کنید. برای تمام آپدیت‌های بعدی برنامه حتماً باید از **همین کلید** استفاده شود تا کاربران بتوانند نسخه جدید را بدون پاک کردن نسخه قبلی نصب کنند.

تبدیل کلید به فرمت Base64 برای ثبت در GitHub Secrets:
- در لینوکس/مک: `base64 -w 0 my-upload-key.jks` (یا `base64 -i my-upload-key.jks`)
- در ویندوز (PowerShell): `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`

---

## ۲. انتشار خودکار در GitHub Releases

1. پروژه را از منوی Google AI Studio به مخزن GitHub خود Push کنید.
2. در مخزن GitHub وارد مسیر **Settings → Secrets and variables → Actions** شوید و ۳ Secret زیر را اضافه کنید:
   - `ANDROID_KEYSTORE_BASE64`: متن Base64 فایل `my-upload-key.jks`
   - `STORE_PASSWORD`: رمز Keystore
   - `KEY_PASSWORD`: رمز کلید (`upload`)
3. برای انتشار نسخه:
   - یا یک تگ نسخه بسازید و Push کنید (مثلاً `git tag v1.0 && git push origin v1.0`)
   - یا در GitHub وارد تب **Actions** شوید، روی **Build & Publish Release APK** بزنید و **Run workflow** را اجرا کنید.

### لینک مستقیم دانلود عمومی (برای ارسال به دیگران)
پس از اتمام اجرا، لینک مستقیم و دائمی آخرین نسخه همیشه این آدرس است (نام کاربری و نام مخزن خودتان را جایگزین کنید):

```text
https://github.com/<USERNAME>/<REPO>/releases/latest/download/IROX-Daily-Report.apk
```

این لینک در مرورگر گوشی (کروم، سافاری و...) مستقیماً دانلود فایل `IROX-Daily-Report.apk` را شروع می‌کند.

---

## ۳. راهنمای کوتاه نصب روی گوشی (برای کاربران، بدون USB)

1. لینک مستقیم دانلود را در مرورگر گوشی باز کنید تا فایل `IROX-Daily-Report.apk` دانلود شود.
2. پس از اتمام دانلود، روی فایل دانلودشده بزنید (یا از نوار اعلان / برنامه Files گوشی آن را باز کنید).
3. اگر اندروید پیام امنیتی «نصب از منابع ناشناس» نمایش داد، گزینه **Settings** را بزنید و تیک **Allow from this source / مجاز کردن از این منبع** را روشن کنید.
4. به صفحه قبل برگردید و دکمه **Install / نصب** را بزنید.
5. اگر Google Play Protect پیام بررسی نشان داد، گزینه **Install anyway** یا اسکن سریع را تأیید کنید.

---

## ۴. راهنمای انتشار نسخه‌های بعدی (آپدیت برنامه)

1. در فایل `app/build.gradle.kts` مقادیر زیر را افزایش دهید:
   - `versionCode` را یک عدد بالا ببرید (مثلاً از `1` به `2`)
   - `versionName` را به‌روز کنید (مثلاً از `"1.0"` به `"1.1"`)
2. تغییرات را به GitHub ارسال کنید و یک تگ جدید مثل `v1.1` بسازید (یا از Actions اجرا کنید).
3. با استفاده از **همان لینک همیشگی** (`releases/latest/download/IROX-Daily-Report.apk`)، کاربران می‌توانند نسخه جدید را روی نسخه قبلی نصب کنند؛ تاریخچه گزارش‌های قبلی و تنظیمات حفظ خواهد شد.
