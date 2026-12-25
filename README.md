# Miraç TV — İlk Prototip

Bu proje OPPO A60 üzerinde çalışacak yatay Android TV launcher prototipidir.

## İlk sürümde
- PS3/Xbox benzeri Bluetooth gamepad için D-pad / A-B-X-Y tuş desteği
- XMB esintili mavi neon arayüz
- YouTube, Netflix, Prime Video, Disney+ ve Play Store başlatma kısayolları
- Saat/tarih ve uygulama içi ekran klavyesi

## APK oluşturma (GitHub Actions)
1. Bu ZIP dosyasını aç.
2. İçindeki `MiracTV` klasörünün içeriğini GitHub deposunun ana dizinine yükle.
3. GitHub > Actions bölümünde `Build Miraç TV APK` iş akışını çalıştır.
4. Tamamlanınca `MiracTV-debug-apk` artifact'ini indir.
5. ZIP içindeki `app-debug.apk` dosyasını OPPO A60'a kur.

## Önemli notlar
- Bu bir ilk prototiptir; uygulama mağazası uygulamalarını telefonda yüklü oldukları sürece açar.
- Netflix/Prime/Disney+ gibi DRM korumalı içeriklerin kablosuz ekran yansıtması bazı TV/telefon kombinasyonlarında siyah ekran verebilir. APK bunu tek başına aşamaz.
- Bluetooth kol tuşlarının eşleşmesi kola ve Android'in tuş eşlemesine göre değişebilir. D-pad ve A/B/X/Y temel eşlemedir.
- Hava durumu ve otomatik uygulama algılama henüz eklenmedi.
