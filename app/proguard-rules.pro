# PdfBox-Android: مكتبة JPEG2000 اختيارية غير مضمّنة
-dontwarn com.gemalto.jp2.JP2Decoder
-dontwarn com.gemalto.jp2.JP2Encoder
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }

# Tesseract: الدوال الأصلية (JNI) تستدعي هذه الأصناف بالاسم
-keep class com.googlecode.tesseract.android.** { *; }

# OkHttp
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
