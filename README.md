# Tua Atlas — 5 Sekmeli Android Seyahat Uygulaması (v1.1)

Kotlin, Jetpack Compose ve Material 3 ile geliştirilmiş 5 sekmeli (**Gezi**, **Takvim**, **Harita**, **Belgeler**, **Ben**) yerel Android uygulaması.

## Özellikler

- **Gezi (`GeziScreen.kt`)**: Doğal dilde Gemini AI rota planlayıcı (`gemini-2.5-flash`), yatay gün seçici ve günün akışı önizlemesi.
- **Takvim (`TakvimScreen.kt`)**: Aylık gezi takvimi, saat bazlı zaman çizelgesi, **Belgeler** sekmesinden otomatik aktarılan ulaşım/hatırlatıcı kayıtları ve **"Günlük rotayı Google Maps'te aç"** düğmesi.
- **Harita (`HaritaScreen.kt`)**: Numaralı durak haritası, **Gemini ile gezilecek yerleri getir** canlı mekan önerileri, yürüyüş mesafesi sıralayıcı ve Google Maps yürüyüş rotası aktarımı.
- **Belgeler (`BelgelerScreen.kt`)**: PDF/görsel seçici (`OpenDocument`), **Ulaşım saati ve hatırlatıcı** formu (Android `AlarmManager` + yerel bildirim kanalı ile cihaz bildirimi) ve Takvim'e otomatik aktarım.
- **Ben (`BenScreen.kt`)**: Günlük adım hedefi, cihaz içi **Gemini API Key** girişi, ilgi alanı kategorileri ve çoklu seyahat yönetimi.

## GitHub Üzerinden Otomatik APK Oluşturma (Önerilen)

Bu proje yerel Kotlin/Jetpack Compose uygulaması olduğu için Expo yerine doğrudan **GitHub Actions** üzerinden ücretsiz APK üretir:

1. ZIP dosyasını çıkarın ve `TuaAtlasAndroid` içindeki tüm dosyaları (`.github/workflows/build-apk.yml` dâhil) yeni bir GitHub deposuna yükleyin.
2. *(İsteğe bağlı)* Gemini API anahtarını APK'ya gömmek için GitHub deponuzda **Settings → Secrets and variables → Actions → New repository secret** yolundan `GEMINI_API_KEY` adıyla anahtarınızı ekleyin. (Anahtarı eklemeden de APK alıp uygulama içi **Ben** sekmesinden girebilirsiniz.)
3. **Actions** sekmesine girin; **Build Android APK** iş akışı otomatik olarak çalışacaktır (veya **Run workflow** ile manuel başlatabilirsiniz).
4. İşlem tamamlandığında sayfanın altındaki **Artifacts** bölümünden **`TuaAtlas-debug-apk`** dosyasını indirip Android telefonunuza kurabilirsiniz.
