# Otomatik Başlat (Android TV)

Âyine TV stick (Android 10) açıldığında seçilen uygulamayı (Ruhun Şehbali) kendiliğinden başlatır.

## Kurulum

1. Stick'te Chrome'u açın, şu adrese gidin:
   `https://github.com/denizafer/ruhun-sehbali-baslat/releases/latest/download/otomatik-baslat.apk`
2. İnen dosyayı açıp **Yükle**'ye basın. Bilinmeyen kaynak izni sorarsa Chrome'a izin verin.
3. **Otomatik Başlat** uygulamasını bir kez açın. Ruhun Şehbali kendiliğinden seçilir; değilse listeden tıklayın.
4. "Şimdi aç (deneme)" ile kontrol edin, sonra stick'i kapatıp açın.

Uygulama `targetSdk 22` ile derlenir; böylece Android 10'da arka plandan başlatma izni kurulumda verilir.
