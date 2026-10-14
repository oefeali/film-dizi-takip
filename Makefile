.PHONY: help run dev test verify e2e package docker-up docker-down clean

help:  ## Bu yardim metni
	@grep -E '^[a-z0-9-]+:.*##' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "}; {printf "  %-12s %s\n", $$1, $$2}'

run:  ## Uygulamayi baslat -> http://127.0.0.1:8080 (ilk acilista ornek veri)
	./mvnw spring-boot:run

dev:  ## Gelistirme profili: sablon/CSS degisiklikleri yeniden baslatmadan gorunur, H2 konsolu acik
	./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

test:  ## Birim testleri
	./mvnw -B test

verify:  ## Birim + entegrasyon testleri ve kapsam kapisi (target/site/jacoco/index.html)
	./mvnw -B verify

e2e:  ## Playwright uctan uca testleri (Node 22+; sunucuyu kendisi baslatir)
	cd e2e && npm ci && npx playwright test

package:  ## Calistirilabilir jar uret (testsiz) -> target/film-dizi-takip-<surum>.jar
	./mvnw -B clean package -DskipTests

docker-up:  ## Docker'da calistir (veri "seans-data" biriminde)
	docker compose up --build

docker-down:  ## Docker ortamini durdur
	docker compose down

clean:  ## Derleme ciktilarini temizle
	./mvnw -B clean
