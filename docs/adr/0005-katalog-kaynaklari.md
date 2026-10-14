# ADR-0005: Katalog kaynakları: TVmaze ve Wikipedia/Wikidata

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

Kullanıcı yapım eklerken künyeyi elle yazmak zorunda kalmamalı. TMDB en zengin kaynak olsa da API anahtarı ve hesap ister. iTunes Search API denendi; filmlerde sonuç dönmedi.

## Karar

Diziler TVmaze'den (anahtarsız, CC BY-SA), filmler Wikipedia araması + Wikidata varlıklarından (anahtarsız) gelir; Türkçe Wikipedia özeti varsa tercih edilir. Kaynaklar `CatalogProvider` arayüzünün arkasındadır; yeni bir kaynak (ör. TMDB) eklemek bir sınıf yazmaktır. Bağlantı 3 sn, okuma 6 sn zaman aşımlıdır; özellik `seans.catalog.enabled=false` ile tamamen kapatılabilir. Atıflar alt bilgide gösterilir.

## Sonuçlar

- (+) Kurulumda anahtar/hesap yok.
- (+) Kaynak erişilemezse form elle doldurulur; uygulama çalışmaya devam eder.
- (−) Film künyesi Wikidata'nın kapsamı kadardır; bazı yapımlarda süre ya da afiş eksik gelebilir.
