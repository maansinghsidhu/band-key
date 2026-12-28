# Gizlilik Politikası — BandKey (`com.northfield.bandkey`)

**Yürürlük Tarihi:** 28 Aralık 2026  
**Yayıncı:** Northfield Software LTD (Geliştirici: Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim:** `maanindersinghsidhu@gmail.com`

## 1. Çevrimdışı Öncelikli &amp; Zorunlu Hesap Yok
BandKey'in temel FCC sınav çalışmaları, vektör şemaları, bant planı atlası, dipol/SWR hesaplayıcısı ve günlük soru bildirimleri Room ve Android DataStore kullanılarak cihazınızda %100 yerel olarak çalışır. Çalışmak için hiçbir hesap oluşturulması veya internet bağlantısı gerekmez.

## 2. İsteğe Bağlı Google ile Oturum Açma &amp; Cloud Firestore Senkronizasyonu
Sınav ilerlemenizi, zayıf alt unsurlarınızı, AI eğitmeni notlarınızı ve kaydedilmiş anten tasarımlarınızı cihazlar arasında senkronize etmek için ayarlarda isteğe bağlı olarak Google ile oturum açmayı seçerseniz:
- Kimlik doğrulama, Google Credential Manager ve Firebase Authentication (`fleet-04-maani`, kiracı `band-key-vwwzu`) aracılığıyla gerçekleştirilir.
- Senkronize edilen kayıtlar kesinlikle Cloud Firestore'daki (`band-key`) özel kullanıcı belgenizin (`/users/{uid}/...`) altında saklanır.
- Kişisel verilerinizi reklam verenlerle veya üçüncü taraf veri brokerleriyle satmaz, kiralamaz veya paylaşmayız.

## 3. İsteğe Bağlı Gemini AI RF Konsept Eğitmeni
**Gemini RF Eğitmenine Sor** öğesine dokunduğunuzda, RF açıklaması oluşturmak için yalnızca seçilen kamu malı FCC soru metni, alt unsur kodu ve şema başlığı Firebase AI Logic (`gemini-2.5-flash`) servisine gönderilir. AI istemlerine hiçbir kişisel kimlik bilgisi dahil edilmez.

## 4. Ödemeler &amp; Google Play Faturalandırma
Abonelikler ve ömür boyu kilit açma işlemleri doğrudan Google Play Faturalandırma aracılığıyla gerçekleştirilir. Northfield Software LTD kredi kartı veya banka bilgilerinizi asla almaz veya saklamaz.

## 5. İzinler &amp; Veri Silme
BandKey sıfır hassas çalışma zamanı izni ister. Bildirimler (`POST_NOTIFICATIONS`), günlük sınav eylemleri için kesinlikle isteğe bağlıdır. İstediğiniz zaman oturumu kapatabilir, yerel çalışma kayıtlarını dışa aktarabilir/silebilr veya `maanindersinghsidhu@gmail.com` adresine e-posta göndererek bulut kaydı silme talebinde bulunabilirsiniz.
