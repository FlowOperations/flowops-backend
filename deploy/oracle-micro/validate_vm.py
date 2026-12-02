import concurrent.futures
import json
import os
from pathlib import Path
import subprocess
import time
import urllib.error
import urllib.request

values = dict(line.split(': ', 1) for line in Path('/etc/flowops/initial-admin.txt').read_text().splitlines() if ': ' in line)
base = os.environ.get('FLOWOPS_TEST_BASE', 'http://127.0.0.1:8081')
origin = base if base.startswith('https://') else 'http://localhost:14200'

def request(path, token=None, body=None, endpoint=base):
    headers = {'Content-Type': 'application/json', 'Origin': origin}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    req = urllib.request.Request(endpoint + path, headers=headers, data=json.dumps(body).encode() if body is not None else None)
    try:
        with urllib.request.urlopen(req, timeout=45) as response:
            raw = response.read()
            return response.status, raw
    except urllib.error.HTTPError as exc:
        return exc.code, b''

started = time.monotonic()
status, raw = request('/api/auth/login', body={'cpf': values['CPF'], 'senha': values['Senha']})
assert status == 200, ('login', status)
auth = json.loads(raw)
token = auth['token']
checks = {'login': status}
for path in ['/api/empresas', '/api/usuarios', '/api/usuarios/administracao', '/api/vinculos/meus', '/api/auditorias/pendentes']:
    status, _ = request(path, token)
    checks[path] = status
    assert status == 200, (path, status)
checks['unauthenticated'] = request('/api/empresas')[0]
assert checks['unauthenticated'] == 401
checks['invalid_input'] = request('/api/auth/login', body={'cpf': 'invalid', 'senha': 'invalid'})[0]
assert checks['invalid_input'] == 400
checks['swagger_disabled'] = request('/v3/api-docs', token, endpoint='http://127.0.0.1:8080')[0]
assert checks['swagger_disabled'] == 404, ('swagger_disabled', checks['swagger_disabled'])
checks['spa_route'] = request('/dashboard')[0]
assert checks['spa_route'] == 200
with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
    results = list(pool.map(lambda _: request('/api/empresas', token)[0], range(24)))
assert results == [200] * 24, results
checks['parallel_reads'] = '24/24 successful, 8 workers'

def memory(service):
    result = subprocess.check_output(['systemctl', 'show', service, '--property=MemoryCurrent', '--value'], text=True).strip()
    return round(int(result) / 1048576, 1) if result.isdigit() else result

available = next(int(line.split()[1]) / 1024 for line in Path('/proc/meminfo').read_text().splitlines() if line.startswith('MemAvailable:'))
report = {'checks': checks, 'elapsed_seconds': round(time.monotonic() - started, 2), 'java_service_mib': memory('flowops'), 'postgresql_service_mib': memory('postgresql@16-main'), 'nginx_service_mib': memory('nginx'), 'system_available_mib': round(available, 1)}
report['base'] = base
Path(os.environ.get('FLOWOPS_TEST_REPORT', '/var/lib/flowops/validation.json')).write_text(json.dumps(report, indent=2))
print(json.dumps(report, indent=2))
