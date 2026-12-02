#!/usr/bin/env bash
set -euo pipefail
# Preserva SSH e as regras existentes. Abre somente a entrada web.
iptables -C INPUT -p tcp -m multiport --dports 80,443 -m conntrack --ctstate NEW -j ACCEPT 2>/dev/null || \
  iptables -I INPUT 1 -p tcp -m multiport --dports 80,443 -m conntrack --ctstate NEW -j ACCEPT
