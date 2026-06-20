# İTÜ GPA

İTÜ GPA, İstanbul Teknik Üniversitesi öğrencilerinin bölümlerine ait ders planlarını görüntüleyerek dönem ve genel not ortalamalarını hesaplayabilmesi için geliştirilmiş bir Android uygulamasıdır.

## Özellikler

- E-posta ile kayıt olma ve giriş yapma
- Fakülte, bölüm ve ders planı seçimi
- Derslere harf notu girme
- Dönem ve genel GPA hesaplama
- Seçilen planın ve notların kullanıcı hesabında saklanması

## Teknik Bilgiler

- **Kotlin** ve **Jetpack Compose** ile modern Android arayüzü
- **Material 3** bileşenleri
- **MVVM** yaklaşımı, `ViewModel` ve `StateFlow` ile arayüz durumu yönetimi
- **Coroutines** ile asenkron işlemler
- Veri erişimini ayıran **Repository** katmanı
- **Retrofit** ve **OkHttp** ile Supabase REST API entegrasyonu
- Supabase Authentication ve PostgreSQL tabanlı veri saklama
- Oturum bilgilerinin `EncryptedSharedPreferences` ile güvenli biçimde saklanması
- **JUnit** ve **MockWebServer** ile birim ve API sözleşme testleri
