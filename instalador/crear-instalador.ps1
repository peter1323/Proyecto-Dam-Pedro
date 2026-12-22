# Crea la version instalable de NGALAXYSTAR para Windows, con Java incluido.
# Necesita un JDK 17 o superior y Maven. Si ademas esta instalado WiX Toolset 3,
# crea un instalador .exe; si no, crea una carpeta con el programa listo para usar.
# Uso:  powershell -ExecutionPolicy Bypass -File instalador\crear-instalador.ps1

$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot)

# 1. Compila la aplicacion y pasa los tests
mvn -B -q clean package
if ($LASTEXITCODE -ne 0) { throw 'La aplicacion no compila o falla algun test' }

# 2. jpackage mete en el programa todo lo que haya en esta carpeta, solo hace falta el .jar
$entrada = 'target\instalador-entrada'
New-Item -ItemType Directory -Force $entrada | Out-Null
Copy-Item 'target\trabajointerfaces-1.0-SNAPSHOT-jar-with-dependencies.jar' "$entrada\ngalaxystar.jar"

$opciones = @(
  '--name', 'NGALAXYSTAR',
  # Hay que subir este numero en cada version para que sustituya a la anterior
  '--app-version', '1.1.1',
  '--vendor', 'Pedro Garcia Vicente',
  '--description', 'Gestion de equipos de baloncesto',
  '--icon', 'instalador\ngalaxystar.ico',
  '--input', $entrada,
  '--main-jar', 'ngalaxystar.jar',
  '--main-class', 'com.mycompany.Vista.Splash',
  '--dest', 'target\instalador'
)

# 3. Con WiX se crea el instalador, sin el solo la carpeta
if (Get-Command candle -ErrorAction SilentlyContinue) {
  # upgrade-uuid no se debe cambiar nunca: sirve para que una version nueva sustituya a la anterior
  $opciones += '--type', 'exe', '--win-per-user-install', '--win-menu', '--win-menu-group', 'NGALAXYSTAR', '--win-shortcut',
    '--win-upgrade-uuid', '6f0c2b1e-5d0a-4c57-9a43-2f8f4f0f7b61'
} else {
  $opciones += '--type', 'app-image'
}
jpackage @opciones
if ($LASTEXITCODE -ne 0) { throw 'jpackage ha fallado' }

Write-Host 'Terminado. Resultado en target\instalador'
