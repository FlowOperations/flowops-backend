#!/usr/bin/env bash
set -euo pipefail
test "$(id -u)" -eq 0
RELEASE=$(cd "$(dirname "$0")" && pwd)
IP=167.234.254.225
case "${1:-}" in
  http)
    # Apenas o desafio ACME fica acessivel sem TLS; nenhuma tela de login.
    install -d -m 755 /var/lib/letsencrypt/.well-known/acme-challenge
    install -m 644 "$RELEASE/nginx-public-http.conf" /etc/nginx/sites-available/flowops-public
    ln -sfn /etc/nginx/sites-available/flowops-public /etc/nginx/sites-enabled/flowops-public
    nginx -t
    install -m 755 "$RELEASE/flowops-web-firewall.sh" /usr/local/sbin/flowops-web-firewall
    install -m 644 "$RELEASE/flowops-web-firewall.service" /etc/systemd/system/flowops-web-firewall.service
    systemctl daemon-reload
    systemctl enable --now flowops-web-firewall.service
    systemctl reload nginx
    printf 'HTTP_ACME_READY\n'
    ;;
  certificate)
    # Executar depois de liberar 80/443 na VCN e confirmar os termos do emissor.
    /opt/certbot/bin/certbot certonly --non-interactive --agree-tos \
      --register-unsafely-without-email --preferred-profile shortlived \
      --webroot --webroot-path /var/lib/letsencrypt \
      --ip-address "$IP" --cert-name "$IP"
    install -m 644 "$RELEASE/nginx-public-https.conf" /etc/nginx/sites-available/flowops-public
    nginx -t
    systemctl reload nginx
    install -d -m 755 /etc/letsencrypt/renewal-hooks/deploy
    install -m 755 "$RELEASE/renew-nginx.sh" /etc/letsencrypt/renewal-hooks/deploy/flowops-nginx
    install -m 644 "$RELEASE/flowops-certbot-renew.service" /etc/systemd/system/flowops-certbot-renew.service
    install -m 644 "$RELEASE/flowops-certbot-renew.timer" /etc/systemd/system/flowops-certbot-renew.timer
    systemctl daemon-reload
    systemctl enable --now flowops-certbot-renew.timer
    printf 'HTTPS_READY\n'
    systemctl list-timers flowops-certbot-renew.timer --no-pager
    ;;
  *) printf 'Uso: sudo bash publish_https.sh http|certificate\n' >&2; exit 2 ;;
esac
