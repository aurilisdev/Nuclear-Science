param([string]$ErrFile = "build_a_err.txt", [int]$Skip = 0, [int]$Take = 100)

$lines = Get-Content $ErrFile
$records = New-Object System.Collections.ArrayList
$current = $null
foreach ($l in $lines) {
    if ($l -match '^(.*\.java):(\d+): Fehler:\s*(.*)$') {
        if ($current) { [void]$records.Add($current) }
        $raw = $Matches[1].Trim()
        $idx = $raw.IndexOf("nuclearscience\src\")
        if ($idx -ge 0) { $raw = "src\" + $raw.Substring($idx + "nuclearscience\".Length) }
        $script:current = [pscustomobject]@{
            File    = $raw
            Line    = [int]$Matches[2]
            Message = $Matches[3].Trim()
            Detail  = ""
        }
    }
    elseif ($current -and $l -match '^\s+(Symbol|Ort):\s*(.*)$') {
        if ($current.Detail) { $current.Detail += " | " }
        $current.Detail += ($Matches[2].Trim())
    }
}
if ($script:current) { [void]$records.Add($script:current) }

# short message codes so the list stays readable
function Short($m) {
    if ($m -match '^Symbol nicht gefunden$') { return 'NOTFOUND' }
    if ($m -match '^Methode start in Klasse (\w+)') { return 'BUILDER_START:' + $Matches[1] }
    if ($m -match '^Typargumente fur| Typargumente für (\S+) ') { return 'TYPEARGS:' + $Matches[1] }
    if ($m -match '^Überschreibt|^Methode überschreibt') { return 'NO_OVERRIDE' }
    if ($m -match '^blit\(') { return 'BLIT' }
    if ($m -match '^nicht abstrakt|^Ist abstrakt|abstrakt, kann nicht') { return 'ABSTRACT' }
    if ($m -match '^Konstruktor (\w+)') { return 'CTOR:' + $Matches[1] }
    if ($m -match '^Methode für (\S+) nicht geeignet') { return 'NO_METHOD:' + $Matches[1] }
    if ($m -match '^Inkompatible Typen:') { return 'INCOMPAT' }
    if ($m -match '^Package (\S+) ist nicht vorhanden$') { return 'NOPKG:' + $Matches[1] }
    return $m
}

$seen = @{}
$out = New-Object System.Collections.ArrayList
foreach ($r in $records) {
    $key = "$($r.File)|$($r.Line)|$(Short $r.Message)"
    if ($seen.ContainsKey($key)) { continue }
    $seen[$key] = $true
    [void]$out.Add(("{0}:{1}  [{2}]  {3}{4}" -f $r.File, $r.Line, (Short $r.Message), $r.Detail, $(if ($r.Detail) { '' } else { '  ' + $r.Message })))
}
Write-Output ("UNIQUE: " + $out.Count)
$out | Select-Object -Skip $Skip -First $Take