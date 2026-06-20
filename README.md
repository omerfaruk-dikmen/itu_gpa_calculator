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

## Veri ve Backend Mimarisi

Ders planı verileri açık kaynaklı [ITU Helper/data](https://github.com/itu-helper/data) projesinden alınmıştır. Bu veriler proje için geliştirilen [`import_to_supabase.py`](scripts/import_to_supabase.py) scriptiyle ayrıştırılıp temizlenerek Supabase REST API üzerinden ilişkisel PostgreSQL tablolarına aktarılmıştır. Android uygulaması ders planlarını bu API üzerinden alır ve kullanıcıya ait seçimleri yine Supabase üzerinde saklar.

| Tablo | Görevi |
| --- | --- |
| `programs` | Fakülte ve lisans programı bilgilerini tutar. |
| `plans` | Programlara ait farklı ders planlarını tutar. |
| `plan_courses` | Dersleri dönem, sıra, kredi ve AKTS bilgileriyle planlara bağlar. |
| `user_profiles` | Kullanıcının seçtiği ders planını Supabase Auth hesabıyla ilişkilendirir. |
| `user_grades` | Kullanıcının derslere verdiği harf notlarını saklar. |

Seçmeli ders grupları, ders kodu olmadan orijinal grup adıyla saklanır ve gruptaki ilk dersin kredi bilgisi temsili kredi olarak kullanılır. Row Level Security (RLS) politikaları katalog tablolarını giriş yapan kullanıcılar için salt okunur tutarken kullanıcıların yalnızca kendi profil ve not verilerini yönetmesine izin verir.
