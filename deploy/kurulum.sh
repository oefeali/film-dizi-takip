#!/usr/bin/env bash
# Sunucuda çalışır (Ubuntu; Oracle Cloud, Google Cloud ya da herhangi bir VPS). Tekrar çalıştırmak güvenlidir:
# ilk seferde Docker'ı kurar, portları açar, alan adı ve parolayı sorar; sonraki seferlerde yalnızca yeni sürümü derleyip başlatır.
# Normalde bilgisayarındaki deploy/yayinla.sh tarafından çağrılır.
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v docker >/dev/null 2>&1; then
  echo "Docker kuruluyor..."
  curl -fsSL https://get.docker.com | sudo sh
fi

# Oracle'ın Ubuntu imajları 80/443'ü sunucu içindeki iptables kurallarıyla kapatır (bulut panelindeki güvenlik listesine ek olarak).
if command -v iptables >/dev/null 2>&1 && ! sudo iptables -C INPUT -p tcp -m multiport --dports 80,443 -j ACCEPT 2>/dev/null; then
  sudo iptables -I INPUT 1 -p tcp -m multiport --dports 80,443 -j ACCEPT
  sudo iptables -I INPUT 1 -p udp --dport 443 -j ACCEPT
  if command -v netfilter-persistent >/dev/null 2>&1; then sudo netfilter-persistent save; fi
fi

if [ ! -f .env ]; then
  ip="$(curl -fsS https://api.ipify.org)"
  default_domain="${ip//./-}.sslip.io"   # alan adın yoksa: IP'yi gösteren ücretsiz ad, HTTPS sertifikası da alınabilir
  read -rp "Alan adı [$default_domain]: " domain
  read -rp "Kullanıcı adı [seans]: " user
  read -rsp "Parola (en az 12 karakter): " pass; echo
  if [ "${#pass}" -lt 12 ]; then echo "[HATA] Parola en az 12 karakter olmalı." >&2; exit 1; fi
  # shortcut: parola birkaç saniye komut argümanında görünür; tek kullanıcılı sunucuda kabul edilebilir (stdin'de satır sonu belirsizliği var)
  hash="$(sudo docker run --rm caddy:2 caddy hash-password --plaintext "$pass")"
  # Tek tırnak: bcrypt özetindeki "$" işaretleri Compose tarafından değişken sanılmasın
  printf "SEANS_DOMAIN=%s\nSEANS_USER=%s\nSEANS_PASSWORD_HASH='%s'\n" "${domain:-$default_domain}" "${user:-seans}" "$hash" > .env
  chmod 600 .env
fi

sudo docker compose -f docker-compose.prod.yml up -d --build
sudo docker image prune -f >/dev/null
echo "Hazır: https://$(sed -n 's/^SEANS_DOMAIN=//p' .env)  (ilk açılışta sertifika alınırken bir dakika sürebilir)"
