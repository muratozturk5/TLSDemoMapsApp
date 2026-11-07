![App Screenshot](https://raw.githubusercontent.com/muratozturkdev/TLSDemoMapsApp/refs/heads/main/screenshots/banner_image.png)

## TLS Demo Maps App

Android (Kotlin) ile geliştirilen, Google Maps üzerinde çalışan ve modern Android mimari bileşenleri (Jetpack Compose, Hilt, Coroutines, Retrofit) kullanan bir örnek uygulama. 
TLS Yazılım firması için geliştirilen demo uygulama harita üzerinden başlangıç ve bitiş noktalarını seçip sonrasında o noktalar arasında bir yol çizer ve kullanıcının bu yol üzerinde hareketini simule eder.

### Özellikler
- **Google Maps entegrasyonu**: Harita görüntüleme, işaretçiler ve Compose ile UI, kullanıcı hareket takibi.
- **Modern Android mimarisi**: Jetpack Compose, Material 3, Hilt DI, Coroutines.

### Gereksinimler
- Android Studio Koala+ veya daha güncel
- JDK 11
- Android SDK 24+ (minSdk 24, targetSdk 36)
- Google Maps API Key

### Hızlı Başlangıç
1) Depoyu klonlayın:
```bash
git clone <repo-url>
cd TLSDemoMapApp
```

2) Google Maps API anahtarınızı `local.properties` dosyasına ekleyin:
```properties
# mevcut ayarların altına ekleyin
MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
```

3) Android Studio ile açın ve senkronize edin. Alternatif olarak komut satırından derleyin:
```bash
./gradlew assembleDebug
```

4) Cihaz/Emülatöre çalıştırın:
```bash
./gradlew installDebug
```

### Mimari ve Teknolojiler
- Dil: Kotlin
- UI: Jetpack Compose, Material 3, Maps Compose
- Architecture: MVI
- DI: Hilt
- Ağ: Retrofit (+ GSON converter, Logging Interceptor)
- Eşzamanlılık: Kotlin Coroutines

### Sorun Giderme
- Harita boş görünüyorsa, `MAPS_API_KEY` geçerli ve ilgili paket/sha-1 ayarlarıyla yetkili olduğundan emin olun.
- Ağ çağrıları başarısızsa: cihazın internet bağlantısını ve TLS/sertifika kısıtlarını kontrol edin.

