# ============================================================
#  신한은행 외환 미니뱅킹 - 빌드 스크립트 (PowerShell)
#  컴파일 -> 실행가능 JAR 생성 -> dist 배포폴더 구성
#
#  이 폴더(C:\shinhan7Work...)는 jar.exe 의 임시파일 이동(move)이
#  실패하는 환경이라, JAR 를 .NET ZipArchive 로 직접 생성한다.
#  (jar.exe 의 'cfm' 대신 동일 결과의 ZIP/JAR 를 바로 기록)
#
#  실행:  powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1
# ============================================================
$ErrorActionPreference = 'Stop'
$proj = $PSScriptRoot
$lib  = Join-Path $proj 'lib\ojdbc8.jar'
$bin  = Join-Path $proj 'bin'
$dist = Join-Path $proj 'dist'
$bsl  = [char]92   # backslash
$fsl  = [char]47   # forward slash

Write-Host '[1/4] 컴파일 (UTF-8)...'
New-Item -ItemType Directory -Force $bin | Out-Null
$sources = Get-ChildItem -Recurse -File (Join-Path $proj 'src') -Filter *.java | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -cp $lib -d $bin $sources
if ($LASTEXITCODE -ne 0) { Write-Host '[실패] 컴파일 오류'; exit 1 }

Write-Host '[2/4] 실행가능 JAR 생성 (ZipArchive)...'
New-Item -ItemType Directory -Force (Join-Path $dist 'lib') | Out-Null
$out = Join-Path $dist 'shinhan-fx.jar'
if (Test-Path $out) { Remove-Item $out -Force }
Add-Type -AssemblyName System.IO.Compression | Out-Null
$fs = [System.IO.File]::Open($out, [System.IO.FileMode]::Create)
try {
    $zip = New-Object System.IO.Compression.ZipArchive($fs, [System.IO.Compression.ZipArchiveMode]::Create)
    # 매니페스트 (ASCII, BOM 없음)
    $me = $zip.CreateEntry('META-INF/MANIFEST.MF')
    $sw = New-Object System.IO.StreamWriter($me.Open(), (New-Object System.Text.ASCIIEncoding))
    $sw.Write("Manifest-Version: 1.0`r`nMain-Class: com.shinhan.fx.Main`r`nClass-Path: lib/ojdbc8.jar`r`n`r`n")
    $sw.Flush(); $sw.Close()
    # bin 의 모든 파일 (.class 등)
    $prefix = $bin.Length + 1
    Get-ChildItem -Recurse -File $bin | ForEach-Object {
        $rel = $_.FullName.Substring($prefix).Replace($bsl, $fsl)
        $e = $zip.CreateEntry($rel)
        $es = $e.Open()
        $bytes = [System.IO.File]::ReadAllBytes($_.FullName)
        $es.Write($bytes, 0, $bytes.Length)
        $es.Close()
    }
    $zip.Dispose()
} finally {
    $fs.Close()
}

Write-Host '[3/4] 라이브러리/설정/SQL 복사...'
Copy-Item $lib (Join-Path $dist 'lib\ojdbc8.jar') -Force
Copy-Item (Join-Path $proj 'db.properties') (Join-Path $dist 'db.properties') -Force
New-Item -ItemType Directory -Force (Join-Path $dist 'sql') | Out-Null
Copy-Item (Join-Path $proj 'sql\*.sql') (Join-Path $dist 'sql') -Force
Copy-Item (Join-Path $proj 'run.bat') (Join-Path $dist 'run.bat') -Force
if (Test-Path (Join-Path $proj 'README_deploy.txt')) {
    Copy-Item (Join-Path $proj 'README_deploy.txt') (Join-Path $dist 'README_deploy.txt') -Force
}

Write-Host '[4/4] 완료'
$size = (Get-Item $out).Length
Write-Host ('============================================================')
Write-Host ("  빌드 완료: {0} ({1:N0} bytes)" -f $out, $size)
Write-Host ('  실행: dist 폴더에서 run.bat 실행')
Write-Host ('============================================================')
