# Aria2DL

مدیر دانلود اندروید با موتور واقعی aria2c و سرویس پیشزمینه.

شناسهٔ برنامه:

`com.saebm.aria2dl`

آرگومانهای ثابت هر دانلود:

`-x 16 -s 16 -k 1M -c`

برنامه با زبان پیشفرض انگلیسی و زبان دوم فارسی ارائه میشود. دانلودهای HTTP/HTTPS، آرگومانهای اضافه، پراکسی HTTP/HTTPS/SOCKS و تاریخچهٔ ماندگار را پشتیبانی میکند. فایل کامل از تاریخچه باز میشود، دانلود ناقص از همان مسیر ادامه مییابد و همهٔ رکوردها همراه فایلهای متعلق به برنامه قابلحذفاند. فایلها در پوشهٔ خارجی اختصاصی برنامه ذخیره میشوند.

## ساخت

```sh
JAVA_HOME=/usr/lib/jvm/java-17-amazon-corretto ./gradlew testDebugUnitTest lintDebug assembleDebug
```

ساخت release به چهار متغیر محیطی `ANDROID_RELEASE_KEYSTORE`، `ANDROID_RELEASE_STORE_PASSWORD`، `ANDROID_RELEASE_KEY_ALIAS` و `ANDROID_RELEASE_KEY_PASSWORD` نیاز دارد.

## موتور و مجوز

فایلهای aria2c از commit `290755e646f62fb26ed4112f6ea2c0e5d6cbea82` پروژهٔ Apache-2.0 زیر گرفته شدهاند:

https://github.com/devgianlu/aria2lib

aria2 تحت GPL-2.0-or-later منتشر میشود. متن مجوزها در `licenses/` است و سورس/اسکریپت بازتولید موتور در پروژهٔ بالادستی زیر قرار دارد:

https://github.com/devgianlu/aria2-android

## تماس

Repository: https://github.com/sae13/aria2dl

Email: saeb@00989133917225.ir

Telegram: https://t.me/saeb_m
