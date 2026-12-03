Add-Type -AssemblyName System.Drawing

$sourceRoot = Join-Path (Get-Location) 'docs\img'
$outputRoot = Join-Path $sourceRoot 'composited'
New-Item -ItemType Directory -Force -Path $outputRoot | Out-Null

Get-ChildItem $sourceRoot -Recurse -File | Where-Object {
  $_.FullName -notlike "$outputRoot*" -and $_.Extension -match '(?i)^\.(png|jpg|jpeg)$'
} | ForEach-Object {
  $image = [System.Drawing.Image]::FromFile($_.FullName)
  try {
    if ($image.Width -lt 1000) { return }
    $bitmap = New-Object System.Drawing.Bitmap $image.Width,$image.Height
    $g = [System.Drawing.Graphics]::FromImage($bitmap)
    $g.DrawImage($image,0,0,$image.Width,$image.Height)

    # Existing desktop sidebar: 208px wide. Reserve 54px below the dashboard item.
    $sidebarWidth = [Math]::Min(208,$image.Width)
    $insertY = 230
    $shift = 54
    $regionHeight = [Math]::Min(520,$image.Height - $insertY - 1)
    $destination = New-Object System.Drawing.Rectangle -ArgumentList (0,($insertY+$shift),$sidebarWidth,$regionHeight)
    $source = New-Object System.Drawing.Rectangle -ArgumentList (0,$insertY,$sidebarWidth,$regionHeight)
    $g.DrawImage($bitmap, $destination, $source, [System.Drawing.GraphicsUnit]::Pixel)

    $sidebarColor = [System.Drawing.Color]::FromArgb(255,42,78,91)
    $g.FillRectangle((New-Object System.Drawing.SolidBrush $sidebarColor),0,$insertY,$sidebarWidth,$shift)
    $menuAsset = [System.Drawing.Image]::FromFile('C:\Users\User\AppData\Local\Temp\codex-clipboard-44fa6fba-4f07-4788-ac8a-c806d6db1882.png')
    try { $g.DrawImage($menuAsset, (New-Object System.Drawing.Rectangle -ArgumentList (0,$insertY,$sidebarWidth,$shift)), (New-Object System.Drawing.Rectangle -ArgumentList (0,0,$menuAsset.Width,$menuAsset.Height)), [System.Drawing.GraphicsUnit]::Pixel) } finally { $menuAsset.Dispose() }

    $relative = $_.FullName.Substring($sourceRoot.Length).TrimStart('\')
    $target = Join-Path $outputRoot $relative
    New-Item -ItemType Directory -Force -Path (Split-Path $target) | Out-Null
    $bitmap.Save($target,[System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bitmap.Dispose()
    Write-Output $target
  } finally { $image.Dispose() }
}


