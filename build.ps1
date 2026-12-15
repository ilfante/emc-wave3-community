param(
    [ValidateSet('brightness','steering','all')][string]$App = 'all',
    [string]$Sdk = $env:ANDROID_SDK_ROOT,
    [string]$Jdk = $env:JAVA_HOME,
    [string]$BuildTools = '36.0.0',
    [string]$Platform = 'android-35',
    [string]$KeyDirectory = (Join-Path $env:LOCALAPPDATA 'EMCCommunity\signing')
)
$ErrorActionPreference = 'Stop'
if (!$Sdk) { $Sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
if (!$Jdk) { $Jdk = 'C:\Program Files\Android\Android Studio\jbr' }
$tools = Join-Path $Sdk "build-tools\$BuildTools"
$android = Join-Path $Sdk "platforms\$Platform\android.jar"
$java = Join-Path $Jdk 'bin\java.exe'
$javac = Join-Path $Jdk 'bin\javac.exe'
$keytool = Join-Path $Jdk 'bin\keytool.exe'
$d8 = Join-Path $tools 'lib\d8.jar'
$signer = Join-Path $tools 'lib\apksigner.jar'
$aapt = Join-Path $tools 'aapt2.exe'
$zipalign = Join-Path $tools 'zipalign.exe'
foreach ($f in @($android,$java,$javac,$keytool,$d8,$signer,$aapt,$zipalign)) {
    if (!(Test-Path -LiteralPath $f -PathType Leaf)) { throw "Missing tool: $f" }
}
function Run([string]$Exe,[string[]]$Arguments) {
    & $Exe @Arguments
    if ($LASTEXITCODE -ne 0) { throw "Failed ($LASTEXITCODE): $Exe" }
}
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$dist = Join-Path $PSScriptRoot 'dist'
New-Item -ItemType Directory -Force -Path $dist,$KeyDirectory | Out-Null
$names = if ($App -eq 'all') { @('brightness','steering') } else { @($App) }
foreach ($name in $names) {
    $source = Join-Path $PSScriptRoot "apps\$name"
    $work = Join-Path $PSScriptRoot ('build\' + $name + '-' + [Guid]::NewGuid().ToString('N'))
    $classes = Join-Path $work 'classes'; $dex = Join-Path $work 'dex'
    New-Item -ItemType Directory -Force -Path $classes,$dex | Out-Null
    $src = Join-Path $source 'MainActivity.java'; $manifest = Join-Path $source 'AndroidManifest.xml'
    Run $javac @('-encoding','UTF-8','--release','8','-classpath',$android,'-d',$classes,$src)
    $inputs = @(Get-ChildItem -LiteralPath $classes -Recurse -Filter '*.class' | ForEach-Object FullName)
    Run $java (@('-cp',$d8,'com.android.tools.r8.D8','--lib',$android,'--min-api','28','--output',$dex) + $inputs)
    $compiled = Join-Path $work 'resources.zip'; $raw = Join-Path $work 'raw.apk'; $aligned = Join-Path $work 'aligned.apk'
    Run $aapt @('compile','--dir',(Join-Path $source 'res'),'-o',$compiled)
    Run $aapt @('link','-o',$raw,'-I',$android,'--manifest',$manifest,$compiled)
    $zip = [IO.Compression.ZipFile]::Open($raw,[IO.Compression.ZipArchiveMode]::Update)
    try { [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,(Join-Path $dex 'classes.dex'),'classes.dex') | Out-Null } finally { $zip.Dispose() }
    Run $zipalign @('-f','4',$raw,$aligned)
    $key = Join-Path $KeyDirectory "$name.p12"
    if (!(Test-Path -LiteralPath $key -PathType Leaf)) {
        Write-Host 'Create a local signing password when prompted. Keep the key and password private.'
        Run $keytool @('-genkeypair','-keystore',$key,'-storetype','PKCS12','-alias','emc','-keyalg','RSA','-keysize','2048','-validity','3650','-dname','CN=EMC Community Local Build')
    }
    $output = Join-Path $dist "emc-$name.apk"
    Run $java @('-jar',$signer,'sign','--min-sdk-version','28','--ks',$key,'--ks-key-alias','emc','--out',$output,$aligned)
    Run $java @('-jar',$signer,'verify','--min-sdk-version','28','--verbose',$output)
    Write-Host "Built: $output" -ForegroundColor Green
}
Write-Host 'Build only. No device changes.'
