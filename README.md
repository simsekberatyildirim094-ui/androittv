# Miraç TV 1.1 — güncellenmiş kaynak

Bu proje OPPO A60 üzerinde yatay çalışan Android TV arayüzüdür. Android tarafı Kotlin, ana arayüz ise Android WebView içinde çalışan HTML/CSS/JavaScript'tir.

## Bu sürümde yapılanlar
- Ana menü, Video, Müzik, Uygulamalar, Canlı TV, Fotoğraf, Oyun ve Ayarlar kategorileri.
- Kategori değişince içerik listesinin gerçekten değişmesi.
- Android'in görünür kıldığı yüklü başlatılabilir uygulamaları açan Tüm Uygulamalar penceresi.
- Tek odak/seçim mantığı: sol-sağ kategori, yukarı-aşağı liste, X/onay seçimi.
- PS3/Xbox uyumlu tuşlarda X ve A seç/onay, B geri, Y ana ekran, Select klavye.
- Launcher açıkken sol analog (joystick AXIS_X/AXIS_Y) ekrandaki fare imlecini hareket ettirir; X tıklar.
- Resmî kanal sayfalarını Miraç TV'nin aynı WebView ekranında açan Canlı TV bölümü.
- Geri tuşu kanal sayfasından önceki ekrana döner.
- WebView'de JavaScript, DOM depolama, çerez ve medya oynatma ayarları etkinleştirildi.

## Canlı TV hakkında önemli not
Canlı TV listesi yayıncıların resmî web sayfalarını Miraç TV'nin WebView alanında açar. Bu, yayıncı sayfasının kendi oynatıcısını kullanır; uygulama içine bağımsız bir HLS/DRM oynatıcı gömüldüğü anlamına gelmez. Yayıncı bazı cihazlarda WebView oynatımını engelleyebilir, oturum/çerez isteyebilir veya yayın hakları nedeniyle yayını göstermeyebilir. Özellikle TV8 sayfası tarayıcının HLS desteğine bağlı olduğunu belirtiyor. Bu durumda kanalın resmî uygulaması veya uyumlu tarayıcısı gerekebilir.

## Kumanda hakkında önemli not
Sol analog imleç kontrolü Miraç TV'nin kendi ana arayüzünde çalışır. Prime Video ve Disney+ gibi başka uygulamalara geçildiğinde bu sürüm sistem genelinde fare katmanı/erişilebilirlik servisi kurmaz. Bu uygulamaların kendi gamepad desteği varsa onu kullanır; yoksa harici sistem çapında fare kontrolü ayrı bir Android erişilebilirlik/overlay modülü olarak geliştirilip OPPO A60 üzerinde ayrıca test edilmelidir. Bu sürümde o özellik tamamlanmış gibi gösterilmemektedir.

## APK oluşturma (GitHub Actions)
1. ZIP içeriğini aç.
2. `androittv-main` klasörünün içeriğini GitHub deposunun ana dizinine yükle (klasörün kendisini iç içe yükleme).
3. GitHub > Actions bölümünden **Build Miraç TV APK** iş akışını çalıştır.
4. İşlem tamamlanınca `MiracTV-debug-apk` artifact'ini indir.
5. ZIP içindeki `app-debug.apk` dosyasını OPPO A60'a kur.

## Teknik
- Android applicationId: `com.miractv.launcher`
- versionCode: `2`
- versionName: `1.1`
- compileSdk: 35
- minSdk: 23
- Java/Kotlin target: 17
