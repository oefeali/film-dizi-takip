#!/usr/bin/env bash
# Bilgisayarından sunucuya yayınlar (Windows'ta Git Bash ile). İlk kurulum ve her güncelleme için aynı komut:
#   deploy/yayinla.sh ubuntu@SUNUCU_IP -i ~/Downloads/ssh-key.key
# Son commit'teki kodu gönderir (kaydedilmemiş değişiklikler gitmez); sunucuda GitHub erişimi gerekmez.
set -euo pipefail
if [ $# -lt 1 ]; then echo "Kullanım: $0 kullanici@sunucu [ssh seçenekleri, örn. -i anahtar.key]" >&2; exit 1; fi
target="$1"; shift
cd "$(dirname "$0")/.."

# shortcut: silinen dosyalar sunucuda kalır (tar yalnızca yazar); derlemeyi etkilemez, gerekirse ~/seans silinip yeniden yayınlanır.
git archive --format=tar HEAD | ssh "$@" "$target" 'mkdir -p ~/seans && tar -x -C ~/seans'
ssh -t "$@" "$target" 'bash ~/seans/deploy/kurulum.sh'
