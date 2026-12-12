$ErrorActionPreference = 'Stop'
$success = 0
$cdfw = 'https://services2.arcgis.com/Uq9r85Potqm3MfRV/arcgis/rest/services/biosds2897_fmu/FeatureServer/0/query?where=1%3D1&outFields=WaterName%2CWeekOfPlantStart%2CAnnouncePeriod%2CFishType%2CCounties%2CStockingWaterID%2CLat%2CLon&returnGeometry=false&resultRecordCount=2&f=json'
try {
  $r = Invoke-RestMethod -Uri $cdfw -TimeoutSec 20
  if ($r.error -or -not ($r.PSObject.Properties.Name -contains 'features')) { throw 'CDFW returned an error or missing features' }
  $r | ConvertTo-Json -Depth 8
  Write-Host 'CDFW query succeeded' -ForegroundColor Green
  $success++
} catch { Write-Warning "CDFW not verified: $_" }
try {
  $w = Invoke-RestMethod -Uri 'https://api.open-meteo.com/v1/forecast?latitude=34.09&longitude=-117.808&current=temperature_2m,wind_speed_10m,precipitation&temperature_unit=fahrenheit&wind_speed_unit=mph&precipitation_unit=inch&timezone=America%2FLos_Angeles' -TimeoutSec 20
  if (-not $w.current) { throw 'Missing current weather response' }
  $w.current | ConvertTo-Json
  Write-Host 'Open-Meteo query succeeded' -ForegroundColor Green
  $success++
} catch { Write-Warning "Open-Meteo not verified: $_" }
if ($success -eq 0) { throw 'Neither public API was verified. Check internet connectivity.' }
