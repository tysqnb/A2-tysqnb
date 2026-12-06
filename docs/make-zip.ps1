# Rebuilds A2-zwang105.zip from this project, one level up from the project
# folder. The brief wants the whole project, source included, but not the
# build output, the git history or the backup files the program writes.
#
#     powershell -ExecutionPolicy Bypass -File docs\make-zip.ps1
#
$ErrorActionPreference = "Stop"

$project = Split-Path -Parent $PSScriptRoot
$name = "A2-zwang105"
$zip = Join-Path (Split-Path -Parent $project) "A2-zwang105.zip"

if (Test-Path $zip) { Remove-Item $zip -Force }

$staging = Join-Path ([System.IO.Path]::GetTempPath()) ("a2zip-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $staging | Out-Null

try {
    $copy = Join-Path $staging $name
    Copy-Item -Path $project -Destination $copy -Recurse

    # Things the marker does not need and should not have to scroll past.
    foreach ($junk in @("bin", "out", ".git", ".idea")) {
        $path = Join-Path $copy $junk
        if (Test-Path $path) { Remove-Item $path -Recurse -Force }
    }
    $dataFolder = Join-Path $copy "data"
    if (Test-Path $dataFolder) {
        Get-ChildItem $dataFolder -File | Remove-Item -Force
    }

    Compress-Archive -Path $copy -DestinationPath $zip -CompressionLevel Optimal

    $size = [math]::Round((Get-Item $zip).Length / 1KB, 1)
    Write-Host "wrote $zip ($size KB)"
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($zip)
    try {
        Write-Host ""
        Write-Host "$($archive.Entries.Count) entries:"
        $archive.Entries | Sort-Object FullName | ForEach-Object {
            Write-Host ("  {0,-46} {1,7} bytes" -f $_.FullName, $_.Length)
        }
    }
    finally {
        $archive.Dispose()
    }
}
finally {
    if (Test-Path $staging) { Remove-Item $staging -Recurse -Force }
}
