param([string]$Sdk = $env:ANDROID_HOME)
$ErrorActionPreference='Stop'
if(!$Sdk){throw 'Pass -Sdk with Android SDK path'}
$root=Split-Path $PSScriptRoot -Parent
$build=Join-Path $root 'build/release-probe'
$source=Join-Path $root 'test_support/release-probe'
$tools=Join-Path $Sdk 'build-tools/36.1.0'
$androidJar=Join-Path $Sdk 'platforms/android-37.0/android.jar'
New-Item -ItemType Directory -Force -Path "$build/classes","$build/dex" | Out-Null
& "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -source 8 -target 8 -classpath $androidJar -d "$build/classes" "$source/SnapshotProbe.java" "$source/ReleaseCasesProbe.java"
if($LASTEXITCODE -ne 0){throw 'javac failed'}
$classFiles=@(Get-ChildItem -LiteralPath "$build/classes" -Recurse -Filter '*.class' | ForEach-Object {$_.FullName})
& "$tools/d8.bat" --lib $androidJar --output "$build/dex" $classFiles
if($LASTEXITCODE -ne 0){throw 'd8 failed'}
& "$tools/aapt2.exe" link -I $androidJar --manifest "$source/AndroidManifest.xml" -o "$build/unsigned.apk"
if($LASTEXITCODE -ne 0){throw 'aapt2 failed'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip=[System.IO.Compression.ZipFile]::Open("$build/unsigned.apk",[System.IO.Compression.ZipArchiveMode]::Update)
try{[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,"$build/dex/classes.dex",'classes.dex') | Out-Null}finally{$zip.Dispose()}
$signing=@{}
Get-Content "$root/keystore.properties" | Where-Object {$_ -match '^([^#=]+)=(.*)$'} | ForEach-Object {$signing[$Matches[1].Trim()]=$Matches[2].Trim()}
# apksigner đọc mật khẩu qua môi trường, không ghi chúng vào dòng lệnh/log.
$env:A14_PROBE_STORE_PASS=$signing.storePassword
$env:A14_PROBE_KEY_PASS=$signing.keyPassword
try{
 & "$tools/apksigner.bat" sign --ks (Join-Path $root $signing.storeFile) --ks-key-alias $signing.keyAlias --ks-pass env:A14_PROBE_STORE_PASS --key-pass env:A14_PROBE_KEY_PASS --out "$build/probe.apk" "$build/unsigned.apk"
 if($LASTEXITCODE -ne 0){throw 'Signing failed'}
}finally{Remove-Item Env:A14_PROBE_STORE_PASS,Env:A14_PROBE_KEY_PASS -ErrorAction SilentlyContinue}
Write-Output "$build/probe.apk"
