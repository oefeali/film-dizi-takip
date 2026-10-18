#!/usr/bin/env sh
# Seans - Linux/macOS baslatici
# Kullanim:  ./baslat.sh
set -e
cd "$(dirname "$0")"

if ! command -v java >/dev/null 2>&1; then
  echo "[HATA] Java bulunamadi. JDK 17 ya da ustu kurulu olmali." >&2
  exit 1
fi

# pom.xml'deki surumun jar'i: target/ icinde eski surumler kalmis olabilir ve
# tekrarlanabilir derleme jar tarihlerini sabitledigi icin "en yeni dosya" secilemez.
VERSION="$(sed -n '/<artifactId>film-dizi-takip<\/artifactId>/{n;s:.*<version>\(.*\)</version>.*:\1:p;}' pom.xml)"
JAR="target/film-dizi-takip-${VERSION}.jar"
if [ ! -f "$JAR" ]; then
  echo "Uygulama dosyasi yok; derleniyor (./mvnw clean package -DskipTests)..."
  chmod +x ./mvnw
  ./mvnw -B -q clean package -DskipTests
fi

PORT="${PORT:-8080}"
URL="http://127.0.0.1:${PORT}/"
echo "============================================================"
echo "  Seans        ->  ${URL}"
echo "  API belgesi  ->  ${URL}swagger-ui.html"
echo "  Veriler      ->  ${SEANS_DATA_DIR:-./data}"
echo "  (Durdurmak icin Ctrl+C)"
echo "============================================================"

# Uygulama acilinca tarayiciyi ac (varsa)
(
  sleep 8
  if command -v xdg-open >/dev/null 2>&1; then xdg-open "$URL" >/dev/null 2>&1
  elif command -v open >/dev/null 2>&1; then open "$URL"
  fi
) &

exec java -jar "$JAR"
