# Gizlilik Politikası — InkMatrix

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**İletişim:** `maanindersinghsidhu@gmail.com`  
**Çevrimiçi Politika:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Çevrimdışı Öncelikli & Sıfır İzleme
InkMatrix; kıyafet beden-seri teklifleri, serigrafi/nakış maliyet hesaplama ve üretim iş bileti/CSV dışa aktarımları için varsayılan olarak %100 çevrimdışı çalışır. **Sıfır reklam** görüntüleriz ve **sıfır üçüncü taraf reklam SDK'sı veya davranışsal analitik izleyicisi** barındırırız.

## 2. Yerel Olarak Saklanan Veriler
Teklifler, boş kıyafet fiyatları, Pantone istasyon ön ayarları ve atölye saatlik ücret tercihleri, Android Room ve DataStore Preferences kullanılarak cihazınızda yerel olarak saklanır.

## 3. İsteğe Bağlı Bulut Senkronizasyonu & Google ile Oturum Açma
Ayarlardan Google ile oturum açmayı seçerseniz InkMatrix; Google Credential Manager, kiracı yalıtımlı bir Firebase Authentication kiracısı (`ink-matrix-bkdes`) ve tekliflerinizi yalnızca `/users/{uid}/` altında yedeklemek ve senkronize etmek için özel bir Cloud Firestore veritabanı (`ink-matrix`) kullanır.

## 4. Desen Özellikleri AI (Gemini 2.5 Flash)
Yapay zeka tahmini için açıkça bir desen mockup görseli seçtiğinizde, seçilen görsel renk ayrımı ve dikiş tahminlerini döndürmek amacıyla yalnızca Firebase AI Logic (`gemini-2.5-flash`) üzerinden işlenir. Çevrimdışıyken InkMatrix, ağ iletimi olmaksızın yerel cihaz üzerinde sezgisel renk analizi gerçekleştirir.

## 5. Satın Alımlar & Veri Silme
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri Google Play Billing tarafından işlenir. Yerel verileri silmek için uygulamayı kaldırın veya Katalog sekmesindeki kaydedilmiş teklifleri silin. Bulut verilerinin silinmesini talep etmek için `maanindersinghsidhu@gmail.com` adresine başvurun.