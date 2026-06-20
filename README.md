# İTÜ GPA

İTÜ öğrencilerinin müfredat planlarını, harf notlarını ve dönem/genel GPA değerlerini takip etmesi için Jetpack Compose uygulaması.

## Supabase kurulumu

1. Supabase Dashboard → Authentication → Sign In / Providers → Email bölümünde **Confirm email** seçeneğini kapatın. Uygulama kayıt sonrasında anında oturum bekler.
2. [`supabase_setup.sql`](supabase_setup.sql) dosyasını SQL Editor'da çalıştırın.
3. Son sorgudaki `imported_program_count` sıfırsa katalog importunu tamamlayın.
4. `local.properties.example` dosyasındaki alanları yerel `local.properties` dosyasına ekleyin.

Uygulamada yalnızca publishable key bulunur. Secret veya service-role key mobil uygulamaya eklenmemelidir.

## Derleme

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```
