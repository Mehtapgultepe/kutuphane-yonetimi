# Kütüphane Yönetimi

İleri Nesne Tabanlı Programlama final projesi. Java 17, Maven ve JUnit 5 kullanır. Kod yalnızca birim testleriyle çalışır (113 test).

## Eclipse'te açma
File → Import → Maven → Existing Maven Projects. Klasörü seç ve Finish'e tıkla.

## Testleri çalıştırma
`src/test/java` klasörüne sağ tıkla → Run As → JUnit Test. Terminalden: `mvn test`.

## Kurallar
| Materyal | Ödünç süresi |
|---|---|
| Kitap | 21 gün |
| DVD | 7 gün |
| Dergi | 14 gün |

| Üye | Ödünç limiti | Günlük ceza |
|---|---|---|
| Öğrenci | 3 | 2 TL |
| Öğretim üyesi | 10 | 1 TL |

Ödenmemiş cezası olan üye yeni materyal ödünç alamaz.

## Tasarım
- **Strategy:** `MembershipPolicy` (öğrenci / öğretim üyesi kuralları)
- **Factory:** `MaterialFactory`, `MemberFactory`
- **Repository:** `Repository<T>` ve bellek içi gerçekleştirimler
- **Facade:** `Library`
- Hatalar `LibraryException`'dan türeyen unchecked exception'larla bildirilir.

UML diyagramları: [alan modeli](docs/uml/alan-modeli.png), [servis katmanı](docs/uml/servis-katmani.png), [exception hiyerarşisi](docs/uml/exception-hiyerarsisi.png).
