# Miraç TV 1.2 — güncellenmiş kaynak

Bu proje OPPO A60 üzerinde yatay çalışan Android TV arayüzüdür. Android tarafı Kotlin, ana arayüz ise Android WebView içinde çalışan HTML/CSS/JavaScript'tir.

## 1.2 sürümünde yapılan düzeltmeler
- Canlı TV / uzun uygulama listelerinde dikey kaydırma açıldı; liste artık içerik alanı içinde kayar.
- Seçili öğe, aşağı/yukarı gezinirken otomatik görünür alana alınır.
- Kumanda ile üst kategori çubuğuna çıkış eklendi: listedeki ilk öğedeyken Yukarı, üst menüye taşır.
- Üst menüde X ile seçili kategoriye girilir; aşağı ile listeye geçilir.
- Sol analog imleç kontrolü ve X ile tıklama mevcut davranışı korunarak bırakıldı.
- Kanal sayfası yüklenemez veya HTTP hatası verirse uygulama 20 saniyelik bekleme sınırı ve hata mesajıyla ana ekrana döner.
- Kanal sayfaları açılırken AndroidTV JavaScript köprüsü kaldırılır; ana uygulamaya dönünce tekrar eklenir.
- Sürüm 1.2 / versionCode 3 olarak güncellendi.
- GitHub Actions için tek derleme iş akışı bırakıldı; Gradle 8.9 ve Java 17 açıkça kuruluyor.

## Kumanda
- Sol analog: ekrandaki fare imlecini hareket ettirir.
- X / A / Enter: seç veya tıkla.
- O / B: geri.
- △ / Y: ana menü.
- Select: klavye paneli.
- Yön tuşları: listede gezinme; ilk öğedeyken Yukarı ile üst kategori menüsüne geçiş.

## Canlı TV konusunda önemli sınır
Mevcut kanal kataloğundaki bağlantılar yayıncıların resmî web sayfalarıdır. Bu sürüm, yayıncıların doğrudan ve herkese açık HLS yayın adreslerine sahip olduğumuzu varsaymaz; yayın sayfalarını WebView içinde açar. Bu nedenle bazı yayıncıların sayfası OPPO A60/WebView üzerinde video oynatmayı engelleyebilir veya takılabilir.

Bu güncelleme sayfa yüklenme hatalarında uygulamanın kilitli kalmasını önlemeye çalışır; **TV8 dahil bütün kanalların canlı yayınını çalışır hale getirdiği iddia edilmemektedir.** Bunun için yayıncının herkese açık, yasal olarak kullanılmasına izin verilen doğrudan yayın adresi veya resmî API gerekir. DRM, oturum veya erişim kısıtlamaları aşılmaz. Uygulamaya gerçek yerel HLS oynatıcı eklemek, doğrulanmış yayın adresleri sağlandığında sonraki aşamadır.

## APK oluşturma (GitHub Actions)
1. ZIP'i aç.
2. `androittv-main` klasörünün **içindekileri** GitHub deposunun ana dizinine yükle. `app`, `.github`, `build.gradle`, `settings.gradle` aynı seviyede olmalı.
3. GitHub'da `.github/workflows/android.yml` dosyasının gerçekten depoda bulunduğunu kontrol et. Gizli `.github` klasörü tarayıcı yüklemesinde atlanırsa workflow çalışmaz; bu klasörü GitHub web arayüzünde dosya oluşturma yoluyla ekle veya GitHub Desktop kullan.
4. GitHub > Actions > **Build Miraç TV APK** > Run workflow.
5. Başarılı işlemden sonra `MiracTV-1.2-debug-apk` artifact'ini indirip içindeki APK'yı OPPO A60'a kur.

## Teknik
- applicationId: `com.miractv.launcher`
- versionCode: `3`
- versionName: `1.2`
- compileSdk: 35
- minSdk: 23
- Java/Kotlin target: 17
- Android Gradle Plugin: 8.7.3
- Kotlin plugin: 2.0.21
- Gradle: 8.9
