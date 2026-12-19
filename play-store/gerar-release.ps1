<#
.SYNOPSIS
    Compila, valida e empacota os artefatos de release (v1.0) do Anotaí para publicação no Google Play Console.
.DESCRIPTION
    1. Valida a existência de keystore.properties e do arquivo .jks de upload.
    2. Valida todas as imagens em play-store/imagens (dimensões, tamanho e canal alfa).
    3. Executa .\gradlew.bat clean :app:bundleRelease.
    4. Verifica a assinatura criptográfica do .aab gerado (bloqueia se assinado com Android Debug).
    5. Verifica proguard.map embutido e alinhamento de páginas de 16 KB nas bibliotecas .so.
    6. Copia os artefatos prontos para upload em play-store/dist-v1.0/ com SHA256SUMS.txt.
#>

[CmdletBinding()]
param(
    [switch]$SkipBuild
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$PlayStoreDir = $PSScriptRoot
$KeystorePropsPath = Join-Path $ProjectRoot 'keystore.properties'
$AabSource = Join-Path $ProjectRoot 'app\build\outputs\bundle\release\app-release.aab'
$MappingSource = Join-Path $ProjectRoot 'app\build\outputs\mapping\release\mapping.txt'
$GradleWrapper = Join-Path $ProjectRoot 'gradlew.bat'

function Write-Step([string]$Message) {
    Write-Host "`n==> $Message" -ForegroundColor Cyan
}

function Write-Ok([string]$Message) {
    Write-Host "  [OK] $Message" -ForegroundColor Green
}

function Write-Fail([string]$Message) {
    Write-Host "  [ERRO] $Message" -ForegroundColor Red
}

# 1. Localizar keytool
$Keytool = Get-Command keytool -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source -First 1
if (-not $Keytool) {
    $candidates = @(
        "$env:JAVA_HOME\bin\keytool.exe",
        'C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe'
    )
    foreach ($c in $candidates) {
        if ($c -and (Test-Path $c)) { $Keytool = $c; break }
    }
}
if (-not $Keytool) {
    throw "keytool não encontrado no PATH nem em JAVA_HOME. Instale ou configure o JDK 21."
}

# 2. Validar keystore.properties e .jks
Write-Step "Verificando configuração de assinatura de release"
if (-not (Test-Path $KeystorePropsPath)) {
    Write-Fail "Arquivo 'keystore.properties' não encontrado na raiz do projeto."
    Write-Host ""
    Write-Host "Para gerar sua chave de upload da Google Play (execute uma vez na raiz do projeto):" -ForegroundColor Yellow
    Write-Host "  keytool -genkeypair -v -keystore anotai-upload.jks -alias anotai -keyalg RSA -keysize 2048 -validity 10000" -ForegroundColor White
    Write-Host "  Copy-Item .\keystore.properties.example .\keystore.properties" -ForegroundColor White
    Write-Host "  # Edite keystore.properties com as senhas definidas e execute este script novamente." -ForegroundColor White
    exit 1
}

$props = @{}
foreach ($line in Get-Content $KeystorePropsPath) {
    $trimmed = $line.Trim()
    if ($trimmed -and -not $trimmed.StartsWith('#') -and $trimmed.Contains('=')) {
        $idx = $trimmed.IndexOf('=')
        $k = $trimmed.Substring(0, $idx).Trim()
        $v = $trimmed.Substring($idx + 1).Trim()
        $props[$k] = $v
    }
}

foreach ($required in @('storeFile', 'storePassword', 'keyAlias', 'keyPassword')) {
    if (-not $props.ContainsKey($required) -or [string]::IsNullOrWhiteSpace($props[$required])) {
        throw "Propriedade obrigatória '$required' ausente ou vazia em keystore.properties."
    }
    if ($props[$required] -like 'SUA_SENHA*') {
        throw "Substitua o placeholder '$($props[$required])' em keystore.properties pela senha real."
    }
}

$storeFileFull = if ([System.IO.Path]::IsPathRooted($props['storeFile'])) {
    $props['storeFile']
} else {
    Join-Path $ProjectRoot $props['storeFile']
}

if (-not (Test-Path $storeFileFull)) {
    throw "Arquivo de keystore não encontrado: $storeFileFull"
}
Write-Ok "keystore.properties válido e keystore localizada ($($props['storeFile']), alias '$($props['keyAlias'])')"

# 3. Validar imagens da Play Store
Write-Step "Validando imagens em play-store/imagens"
Add-Type -AssemblyName System.Drawing
$imgDir = Join-Path $PlayStoreDir 'imagens'
$expectedImages = @(
    @{ Name = '01_icone_512x512.png'; Width = 512; Height = 512; ColorType = 6; MaxBytes = 1MB },
    @{ Name = '02_grafico_recursos_1024x500.png'; Width = 1024; Height = 500; ColorType = 2; MaxBytes = 15MB },
    @{ Name = '03_tela_listas_1080x1920.png'; Width = 1080; Height = 1920; ColorType = 2; MaxBytes = 8MB },
    @{ Name = '04_tela_tarefas_ordenacao_1080x1920.png'; Width = 1080; Height = 1920; ColorType = 2; MaxBytes = 8MB },
    @{ Name = '05_tela_sem_duplicados_whatsapp_1080x1920.png'; Width = 1080; Height = 1920; ColorType = 2; MaxBytes = 8MB },
    @{ Name = '06_tela_modo_escuro_1080x1920.png'; Width = 1080; Height = 1920; ColorType = 2; MaxBytes = 8MB }
)

foreach ($spec in $expectedImages) {
    $imgPath = Join-Path $imgDir $spec.Name
    if (-not (Test-Path $imgPath)) {
        throw "Imagem obrigatória ausente: $imgPath"
    }
    $fi = Get-Item $imgPath
    if ($fi.Length -gt $spec.MaxBytes) {
        throw "$($spec.Name) excede o limite de tamanho ($($fi.Length) bytes > $($spec.MaxBytes) bytes)."
    }
    $bytes = [System.IO.File]::ReadAllBytes($imgPath)
    $colorType = $bytes[25]
    $bmp = [System.Drawing.Image]::FromFile($imgPath)
    $w = $bmp.Width
    $h = $bmp.Height
    $bmp.Dispose()
    if ($w -ne $spec.Width -or $h -ne $spec.Height) {
        throw "$($spec.Name): dimensão esperada $($spec.Width)x$($spec.Height), encontrada ${w}x${h}."
    }
    if ($colorType -ne $spec.ColorType) {
        throw "$($spec.Name): ColorType PNG esperado $($spec.ColorType), encontrado $colorType."
    }
    Write-Ok "$($spec.Name) (${w}x${h}, ColorType=$colorType, $([math]::Round($fi.Length / 1KB, 1)) KB)"
}

# 4. Compilar bundleRelease
if (-not $SkipBuild) {
    Write-Step "Compilando Android App Bundle (:app:bundleRelease)"
    Push-Location $ProjectRoot
    try {
        & $GradleWrapper clean :app:bundleRelease
        if ($LASTEXITCODE -ne 0) {
            throw "Falha ao executar gradlew :app:bundleRelease (código $LASTEXITCODE)."
        }
    } finally {
        Pop-Location
    }
}

if (-not (Test-Path $AabSource)) {
    throw "AAB não encontrado em: $AabSource"
}

# 5. Validar certificado do AAB (bloquear Android Debug!)
# Usa locale en_US para contornar bug de tradução pt_BR do keytool no JDK 21 (MissingFormatArgumentException)
Write-Step "Verificando assinatura criptográfica do AAB"
$certOutput = (& $Keytool '-J-Duser.language=en' '-J-Duser.country=US' -printcert -jarfile $AabSource 2>&1) -join "`n"
if ($LASTEXITCODE -ne 0) {
    throw "Falha ao ler certificado do AAB:`n$certOutput"
}
if ($certOutput -match 'CN=Android Debug') {
    Write-Fail "O AAB foi assinado com o certificado 'CN=Android Debug' e será rejeitado pelo Google Play Console!"
    exit 1
}
Write-Ok "Certificado de release verificado (não é Android Debug)"
$certOutput -split "`n" | Where-Object { $_ -match 'Owner:|SHA1:|SHA256:|Valid from:' } | ForEach-Object {
    Write-Host "    $_" -ForegroundColor DarkGray
}

# 6. Validar conteúdo interno do AAB (proguard.map e alinhamento 16 KB)
Write-Step "Validando metadados do AAB (proguard.map e alinhamento 16 KB)"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead($AabSource)
try {
    $proguardEntry = $zip.GetEntry('BUNDLE-METADATA/com.android.tools.build.obfuscation/proguard.map')
    if (-not $proguardEntry) {
        throw "proguard.map não encontrado em BUNDLE-METADATA do AAB."
    }
    Write-Ok "proguard.map embutido ($([math]::Round($proguardEntry.Length / 1MB, 2)) MB)"

    foreach ($abi in @('arm64-v8a', 'x86_64')) {
        $soEntries = $zip.Entries | Where-Object { $_.FullName -like "base/lib/$abi/*.so" }
        foreach ($entry in $soEntries) {
            $ms = New-Object System.IO.MemoryStream
            $stream = $entry.Open()
            $stream.CopyTo($ms)
            $stream.Dispose()
            $elf = $ms.ToArray()
            $ms.Dispose()
            $phoff = [BitConverter]::ToUInt64($elf, 32)
            $phentsize = [BitConverter]::ToUInt16($elf, 54)
            $phnum = [BitConverter]::ToUInt16($elf, 56)
            for ($i = 0; $i -lt $phnum; $i++) {
                $off = [int]($phoff + ($i * $phentsize))
                if ([BitConverter]::ToUInt32($elf, $off) -eq 1) {
                    $pAlign = [BitConverter]::ToUInt64($elf, $off + 48)
                    if ($pAlign -lt 16384) {
                        throw "Biblioteca $($entry.FullName) não possui alinhamento de 16 KB (p_align=$pAlign)."
                    }
                }
            }
            Write-Ok "$($entry.FullName) alinhada em 16 KB"
        }
    }
} finally {
    $zip.Dispose()
}

# 7. Ler versionCode / versionName do build.gradle.kts e montar pasta de distribuição
$gradleText = Get-Content (Join-Path $ProjectRoot 'app\build.gradle.kts') -Raw
$versionCode = if ($gradleText -match 'versionCode\s*=\s*(\d+)') { $Matches[1] } else { '1' }
$versionName = if ($gradleText -match 'versionName\s*=\s*"([^"]+)"') { $Matches[1] } else { '1.0' }

$DistDir = Join-Path $PlayStoreDir "dist-v$versionName"
New-Item -ItemType Directory -Path $DistDir -Force | Out-Null

$AabDest = Join-Path $DistDir "anotai-v$versionName-vc$versionCode-release.aab"
Copy-Item -Path $AabSource -Destination $AabDest -Force

$hashLines = @()
$aabHash = (Get-FileHash -Path $AabDest -Algorithm SHA256).Hash
$hashLines += "$aabHash  $(Split-Path -Leaf $AabDest)"

if (Test-Path $MappingSource) {
    $MappingDest = Join-Path $DistDir "mapping-v$versionName-vc$versionCode.txt"
    Copy-Item -Path $MappingSource -Destination $MappingDest -Force
    $mapHash = (Get-FileHash -Path $MappingDest -Algorithm SHA256).Hash
    $hashLines += "$mapHash  $(Split-Path -Leaf $MappingDest)"
}

$ShaPath = Join-Path $DistDir 'SHA256SUMS.txt'
Set-Content -Path $ShaPath -Value $hashLines -Encoding UTF8

Write-Step "Pacote de publicação gerado com sucesso!"
Write-Ok "Pasta de saída: $DistDir"
Write-Ok "App Bundle (AAB): $AabDest ($([math]::Round((Get-Item $AabDest).Length / 1MB, 2)) MB)"
Write-Ok "Checksums SHA-256: $ShaPath"
Write-Host "`nPróximo passo: faça upload de '$(Split-Path -Leaf $AabDest)' no Google Play Console seguindo play-store/CHECKLIST_PUBLICACAO_V1.md." -ForegroundColor Green
