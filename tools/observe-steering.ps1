param([Parameter(Mandatory=$true)][string]$Serial, [string]$Adb='adb')
# Read-only. Prints only matching steering commands; does not inject events.
& $Adb -s $Serial logcat -T 1 -v threadtime | ForEach-Object {
    if ($_ -match '\[CommonService\]\[CmdManager\]\s*:\s*doCmd\s+pcgName\s+(\S+)\s+cmd\s+(258|259)\s+state\s+(\d+)\s+source\s+(\d+)\b') {
        [PSCustomObject]@{ Package=$Matches[1]; Command=$Matches[2]; State=$Matches[3]; Source=$Matches[4] }
    }
}
