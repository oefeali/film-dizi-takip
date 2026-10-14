# ADR-0001: Sunucu tarafında işlenen HTML ve ilerici iyileştirme

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

Uygulama bir Java dersi projesi olarak Spring Boot + Thymeleaf ile başladı. Yeniden tasarımda bir SPA (React/Next) çatısına geçmek de değerlendirildi.

## Karar

Thymeleaf ile sunucu tarafında HTML işlemeye devam edilir. Her sayfa önce JavaScript'siz çalışan düz HTML formlarıyla yazılır; derleme adımı olmayan küçük betikler (`window.Seans` ad alanı) davranışı zenginleştirir: iyimser güncelleme, "Geri al", arama paleti, katalog araması.

## Sonuçlar

- (+) Node/derleme zinciri yok; tek `java -jar` ile çalışır; ders projesinin teknoloji sınırına uyar.
- (+) JavaScript kapalıyken ya da betik hatasında temel işler (süzme, ekleme, silme, geri alma) yine çalışır.
- (+) Katı CSP mümkün: tüm betikler kendi sunucumuzdan, satır içi kod yok.
- (−) Durum iki yerde boyanır (sunucu şablonu + `actions.js`); bunu `data-*` öznitelik sözleşmesi ve E2E testleri dengeler.
