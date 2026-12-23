# Create a desktop shortcut that launches BigRiceScan.jar directly with javaw.
# No console window, no batch file hop.
$ErrorActionPreference = 'Stop'
$dir = Split-Path -Parent $MyInvocation.MyCommand.Path
$desktop = [Environment]::GetFolderPath('Desktop')
$lnk = Join-Path $desktop 'BigRiceScan.lnk'

$javaw = $null
foreach ($candidate in @(
    (Join-Path $env:JAVA_HOME 'bin\javaw.exe'),
    'C:\Program Files\Java\jre1.8.0_311\bin\javaw.exe',
    'C:\Program Files\Java\jdk1.8.0_121\bin\javaw.exe')) {
    if ($candidate -and (Test-Path -LiteralPath $candidate)) { $javaw = $candidate; break }
}
if (-not $javaw) {
    $onPath = Get-Command javaw.exe -ErrorAction SilentlyContinue
    if ($onPath) { $javaw = $onPath.Source }
}
if (-not $javaw) {
    throw 'javaw.exe not found. Install Java 8 first.'
}

$jar = Join-Path $dir 'BigRiceScan.jar'
if (-not (Test-Path -LiteralPath $jar)) {
    throw "BigRiceScan.jar not found next to this script: $jar"
}

$shell = New-Object -ComObject WScript.Shell
$sc = $shell.CreateShortcut($lnk)
$sc.TargetPath = $javaw
$sc.Arguments = '-jar "' + $jar + '"'
$sc.WorkingDirectory = $dir
$sc.IconLocation = Join-Path $dir 'BigRiceScan.ico'
$sc.Description = 'BigRiceScan - intranet web asset mapping and web risk audit'
$sc.WindowStyle = 7
$sc.Save()
Write-Host "shortcut created: $lnk"
Write-Host "  target : $javaw -jar `"$jar`""
