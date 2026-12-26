# Miraç TV 1.3 — geliştirme sürümü

OPPO A60 için yatay Android TV arayüzü. Arayüz Kotlin + WebView tabanlıdır; canlı yayın seçimi artık ayrı bir yerel Media3/ExoPlayer ekranına yönlendirilir.

## 1.3 değişiklikleri
- Canlı TV seçimi yayıncı web sayfasını WebView içinde açmaz; uygulama içindeki yerel Media3 oynatıcı ekranına geçer.
- HLS oynatma için Media3 ExoPlayer + HLS + PlayerView bağımlılıkları eklendi.
- Oynatıcıda yükleniyor/hata durumu, tam ekran görüntü, oynat/duraklat ve kanal yukarı/aşağı kontrolleri var.
- TRT'nin kendi medya alan adlarında yayımlanan HLS adresleri oynatıcıya tanımlandı.
- TV8'in resmî canlı yayın sayfasındaki videoUrl HLS adresi çalışma anında okunup yerel oynatıcıya verilir. Yayıncı sayfası bu adresi sunmazsa TV8 hata mesajı gösterir.
- Doğrudan yayın adresi henüz doğrulanmamış kanallar web sayfasına yönlendirilmez ve başka kanal gibi gösterilmez; açıkça kullanılamıyor mesajı verir.
- PS3 benzeri gamepad/joystick analog hareketi için hem SOURCE_JOYSTICK hem SOURCE_GAMEPAD olayları dinlenir.
- Sürüm 1.3 / versionCode 4.

## Kumanda
- Miraç TV ana ekranında sol analog: ekran imlecini hareket ettirir.
- X / A / Enter: seç / tıkla.
- O / B: geri.
- △ / Y: ana menü.
- Yön tuşları: menüde gezinme.
- Canlı TV oynatıcısında yukarı/aşağı: sonraki/önceki kanal; X/A: oynat/duraklat; O/B: oynatıcıdan çık.

## Önemli sınırlar
- Android, normal bir uygulamanın başka uygulamaların üzerinde sistem genelinde fare imleci/tıklaması enjekte etmesine izin vermez. Bu sürümde analog fare davranışı Miraç TV'nin kendi arayüzü içindir. Prime Video/Disney+ içinde sol analoğu gerçek fareye çevirmek için ayrı bir erişilebilirlik servisi ve kullanıcının Android ayarlarından bu servise izin vermesi gerekir; bu sürüm bunu henüz sağlamaz.
- Harici uygulamalarda PS3 kolunun tuş/klavye davranışı cihazın Android sürücüsünün kolu hangi tuşlar olarak tanıdığına bağlıdır.
- TV8 sayfasından HLS adresi dinamik okunur; yayıncı sayfa yapısını değiştirirse çözümleyici güncellenmelidir.
- TRT HLS adresleri TRT medya sunucularına aittir. Sunucu erişimi, coğrafi kısıt, ağ ve yayıncı değişiklikleri nedeniyle her cihazda kesintisiz oynatma garantisi verilemez.
- ATV, Show TV, Kanal D, Star TV, NOW, NTV, CNN Türk, Habertürk, Kanal 7, Beyaz TV, A Spor, 360, teve2, DMAX ve TLC için bu commit'te doğrulanmış doğrudan yayın adresi bulunmadığından web sitesi açılmaz; oynatıcı kullanılabilir yayın olmadığını bildirir. İzinsiz/şüpheli üçüncü taraf listeler kullanılmaz.

## APK derleme
GitHub > Actions > Build Miraç TV APK workflow'unu çalıştır. Başarılı derleme sonunda MiracTV-1.3-debug-apk artifact'ini indir.
