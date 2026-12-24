# Keeps a test game's window on the second monitor; on a PC with one monitor it does nothing. Touches only Minecraft windows that open after this script starts,
# so the owner's own running game is never moved. Ends after -Seconds.
param([int]$Seconds = 600)
Add-Type -AssemblyName System.Windows.Forms
$other = [System.Windows.Forms.Screen]::AllScreens | Where-Object { -not $_.Primary } | Select-Object -First 1
if (-not $other) { exit }
Add-Type @"
using System; using System.Runtime.InteropServices;
public class W { [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr a, int x, int y, int cx, int cy, uint f); }
"@
$before = @(Get-Process java, javaw -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like 'Minecraft*' } | ForEach-Object { $_.Id })
$end = (Get-Date).AddSeconds($Seconds); $moved = @{}
while ((Get-Date) -lt $end) {
  Get-Process java, javaw -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 -and $_.MainWindowTitle -like 'Minecraft*' -and $before -notcontains $_.Id } | ForEach-Object {
    if (-not $moved[$_.Id] -or $moved[$_.Id] -lt 5) {
      [W]::SetWindowPos($_.MainWindowHandle, [IntPtr]::Zero, $other.Bounds.X, $other.Bounds.Y, 0, 0, 0x0001 -bor 0x0004 -bor 0x0010) | Out-Null  # no resize, no z-order, no focus
      $moved[$_.Id] = 1 + [int]$moved[$_.Id]
    }
  }
  Start-Sleep -Milliseconds 700
}
