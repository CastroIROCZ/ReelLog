$ErrorActionPreference = 'Stop'
$base = 'http://127.0.0.1:8081'
$community = 'http://127.0.0.1:8082'
$tmp = Join-Path ([IO.Path]::GetTempPath()) ('reellog-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $tmp | Out-Null
$cookie = Join-Path $tmp 'cookies.txt'
$otherCookie = Join-Path $tmp 'other.txt'
$entryFile = Join-Path $tmp 'entry.json'
$ids = @()
function CurlJson([string[]]$argsList) {
    $raw = & curl.exe --silent --show-error --fail-with-body @argsList
    if ($LASTEXITCODE -ne 0) { throw "curl failed: $raw" }
    if ($raw) { return (($raw -join "`n") | ConvertFrom-Json) }
}
function Login([string]$user,[string]$password,[string]$jar) {
    $page = (& curl.exe --silent --show-error --fail --cookie-jar $jar "$base/login") -join "`n"
    if ($LASTEXITCODE -ne 0) { throw 'Login page unavailable' }
    $token = [regex]::Match($page,'name="_csrf"\s+value="([^"]+)"').Groups[1].Value
    if (!$token) { throw 'Login CSRF token not found' }
    & curl.exe --silent --show-error --fail --cookie $jar --cookie-jar $jar --output NUL --data-urlencode "username=$user" --data-urlencode "password=$password" --data-urlencode "_csrf=$token" "$base/login"
    if ($LASTEXITCODE -ne 0) { throw 'Login request failed' }
    $session = CurlJson @('--cookie',$jar,"$base/api/session")
    if ($session.username -ne $user) { throw 'Login failed' }
    return $session
}
function WaitPost([string]$id,[bool]$expected) {
    for ($i=0; $i -lt 30; $i++) {
        $posts = @(CurlJson @("$community/api/posts?lakeId=puddingstone&window=all"))
        $found = @($posts | Where-Object { $_.id -eq $id }).Count -gt 0
        if ($found -eq $expected) { return }
        Start-Sleep -Seconds 1
    }
    throw "RabbitMQ projection did not reach expected state for $id (expected public: $expected)"
}
try {
    $password = if ($env:REELLOG_ANGLER_PASSWORD) { $env:REELLOG_ANGLER_PASSWORD } else { 'ReelLog123!' }
    $otherPassword = if ($env:REELLOG_RIVER_PASSWORD) { $env:REELLOG_RIVER_PASSWORD } else { 'ReelLog456!' }
    $session = Login 'angler' $password $cookie
    $null = Login 'river' $otherPassword $otherCookie
    $csrf = "$($session.csrfHeader): $($session.csrfToken)"
    $pacific = [TimeZoneInfo]::ConvertTimeBySystemTimeZoneId([DateTimeOffset]::UtcNow,'Pacific Standard Time')
    $entry = @{ lakeId='puddingstone'; species='Smoke test trout'; caughtDate=$pacific.ToString('yyyy-MM-dd'); bait='Test spoon'; released=$true; arrivalTime='08:00'; catchTime='09:00'; notes='private test note'; publicEntry=$false }
    $entry | ConvertTo-Json -Compress | Set-Content -Encoding ASCII $entryFile
    $private = CurlJson @('--cookie',$cookie,'-H',$csrf,'-F',"entry=@$entryFile;type=application/json","$base/api/diary")
    $ids += $private.id
    if ($private.publicEntry -or $private.minutes -ne 60) { throw 'Private diary calculation failed' }
    $otherDiary = @(CurlJson @('--cookie',$otherCookie,"$base/api/diary"))
    if (@($otherDiary | Where-Object { $_.id -eq $private.id }).Count) { throw 'Private catch leaked to other user' }
    WaitPost $private.id $false
    $entry.publicEntry=$true
    $entry | ConvertTo-Json -Compress | Set-Content -Encoding ASCII $entryFile
    $public = CurlJson @('--cookie',$cookie,'-H',$csrf,'-F',"entry=@$entryFile;type=application/json","$base/api/diary")
    $ids += $public.id
    WaitPost $public.id $true
    $viaFishing = @(CurlJson @('--cookie',$cookie,"$base/api/community/posts?lakeId=puddingstone&window=all"))
    if (-not @($viaFishing | Where-Object { $_.id -eq $public.id }).Count) { throw 'HTTP proxy did not retrieve public post' }
    $board = CurlJson @("$community/api/lakes/puddingstone/leaderboard")
    if (-not @($board.ranks | Where-Object { $_.username -eq 'angler' -and $_.catches -ge 1 }).Count) { throw 'Leaderboard did not count public catch' }
    & curl.exe --silent --show-error --fail --cookie $cookie -H $csrf -X DELETE "$base/api/diary/$($public.id)"
    if ($LASTEXITCODE -ne 0) { throw 'Delete failed' }
    WaitPost $public.id $false
    Write-Host 'PASS: login, private isolation, duration, real RabbitMQ publication, REST proxy, leaderboard, withdrawal' -ForegroundColor Green
    $weather = CurlJson @('--cookie',$cookie,"$base/api/lakes/puddingstone/weather")
    $stock = CurlJson @('--cookie',$cookie,"$base/api/lakes/puddingstone/stocking")
    Write-Host "Weather available: $($weather.available); stocking status: $($stock.status)"
    if (!$weather.available -and $stock.status -ne 'CDFW available') { throw 'Distributed workflow passed but no live public API succeeded in the application' }
    Write-Host 'PASS: at least one live public API call via Fishing Service' -ForegroundColor Green
} finally {
    if ($session) { foreach ($id in $ids) { & curl.exe --silent --output NUL --cookie $cookie -H $csrf -X DELETE "$base/api/diary/$id" } }
    Remove-Item $tmp -Recurse -Force
}
