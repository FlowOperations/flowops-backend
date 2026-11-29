[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$configPath = Join-Path $PSScriptRoot 'application-local.properties'

if (Test-Path -LiteralPath $configPath) {
    Write-Host 'Configuracao local ja existe; nenhum segredo foi alterado.'
    exit 0
}

$randomBytes = New-Object byte[] 48
$generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $generator.GetBytes($randomBytes)
} finally {
    $generator.Dispose()
}

$secret = [Convert]::ToBase64String($randomBytes)
$content = "# Segredo local gerado automaticamente. Nao versionar.`nFLOWOPS_JWT_SECRET=$secret`n"
$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($configPath, $content, $utf8)
Write-Host 'Configuracao local criada com uma chave JWT aleatoria, fora do Git.'
Write-Host 'Inicie o Spring com o diretorio de trabalho na raiz de flowops-backend.'
