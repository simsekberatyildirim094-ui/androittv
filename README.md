# Miraç TV 1.3 — geliştirme sürümü

OPPO A60 için yatay Android TV arayüzü. Canlı TV menüsü 33 kanal içerir ve seçimler WebView/kanal web sayfası yerine uygulama içindeki Media3/ExoPlayer HLS oynatıcısına yönlendirilir.

## Canlı TV kanalları
TRT 1, TRT 2, TRT Haber, TRT Spor, TRT Spor Yıldız, TRT Belgesel, TRT Çocuk, TRT Müzik, TRT Türk, TRT Avaz, TRT Kurdî, TRT Arabi, TRT World, TV8, ATV, Show TV, Kanal D, Star TV, NOW, A Haber, NTV, CNN Türk, Habertürk, Haber Global, 24 TV, Bloomberg HT, A Spor, Kanal 7, Beyaz TV, 360, teve2, DMAX ve TLC.

## 1.3 güncellemeleri
- Canlı TV seçimi yerel Media3/ExoPlayer oynatıcısını açar; kanal sayfaları WebView içinde gösterilmez.
- 33 kanal için HLS adresleri eklendi; yayıncı/CDN adresleri değişebilir, coğrafi/ağ kısıtlamaları olabilir.
- TV8 için yayıncı canlı sayfasından HLS adresi çözümleme denenir; çözümleme başarısızsa listelenen CDN adresi yedek olarak kullanılır.
- Oynatıcıda yükleniyor/hata durumu, tam ekran görüntü, oynat/duraklat ve kanal yukarı/aşağı kontrolleri vardır.
- PS3 benzeri gamepad/joystick analog hareketi için hem SOURCE_JOYSTICK hem SOURCE_GAMEPAD olayları dinlenir.
- Sürüm 1.3 / versionCode 4.

## Kumanda
- Miraç TV ana ekranında sol analog: imleç hareketi.
- X / A / Enter: seç / tıkla.
- O / B: geri.
- △ / Y: ana menü.
- Canlı TV oynatıcısında yukarı/aşağı: sonraki/önceki kanal; X/A: oynat/duraklat; O/B: çık.

## Önemli sınırlar
- Bu HLS adresleri herkese açık kanal listelerinde bulunan CDN uç noktalarından derlenmiştir; tüm kanalların yayıncı tarafından uygulama içinde kullanılmasına açık olduğuna dair ayrı bir lisans teyidi alınmış değildir. Yayıncıların kullanım koşulları ve erişim kısıtları geçerlidir.
- Kod deposunda adres bulunması, yayının şu anda erişilebilir veya OPPO A60 üzerinde test edilmiş olduğu anlamına gelmez. Her kanal cihazda tek tek doğrulanmalıdır.
- Android, normal bir uygulamanın başka uygulamaların üzerinde sistem genelinde fare imleci/tıklaması enjekte etmesine izin vermez. Analog fare davranışı Miraç TV'nin kendi arayüzü içindir. Prime Video/Disney+ içinde gerçek sistem geneli fare için ayrı erişilebilirlik servisi ve kullanıcının Android ayarlarından izin vermesi gerekir; bu sürüm bunu henüz sağlamaz.

## APK derleme
GitHub > Actions > Build Miraç TV APK workflow'unu çalıştır. Başarılı derleme sonunda MiracTV-1.3-debug-apk artifact'ini indir.
