; ============================================================
;  Instalador de GymFit Manager 3.0 (Inno Setup 6)
;  Abre este archivo con Inno Setup Compiler y pulsa Build > Compile (Ctrl+F9).
;  Las rutas son relativas a la carpeta de este archivo.
; ============================================================

#define MyAppName "GymFit Manager"
#define MyAppVersion "3.0"
#define MyAppPublisher "Jose Soto Mantegazza"
#define MyAppURL "https://github.com/pekejose39-collab/Tarea6-7-GymFit"
#define MyAppExeName "GymFitManager.exe"

[Setup]
; Identificador único de la aplicación (no lo cambies entre versiones)
AppId={{7B3E2C41-5A9D-4F6E-9C2B-1D8E4A6F3B20}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppVerName={#MyAppName} {#MyAppVersion}
AppPublisher={#MyAppPublisher}
AppPublisherURL={#MyAppURL}
AppSupportURL={#MyAppURL}
; Se instala en C:\Program Files\GymFit Manager
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
; El asistente deja elegir la carpeta de instalación
DisableDirPage=no
DisableProgramGroupPage=yes
; Página de licencia
LicenseFile=..\LICENCIA.txt
; Permisos de administrador para escribir en Program Files
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
; Salida del instalador
OutputDir=..\instalador
OutputBaseFilename=GymFitManager-{#MyAppVersion}-Setup
SetupIconFile=..\icono\gymfit.ico
UninstallDisplayIcon={app}\{#MyAppExeName}
Compression=lzma2
SolidCompression=yes
WizardStyle=modern

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"

[Files]
; El .exe de Launch4j, el JAR firmado (lleva JavaFX dentro) y el icono
Source: "..\salida\GymFitManager.exe"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\salida\GymFitManager.jar"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\icono\gymfit.ico"; DestDir: "{app}"; Flags: ignoreversion
; Si añades librerías aparte, ponlas en salida\lib y descomenta esta línea:
; Source: "..\salida\lib\*"; DestDir: "{app}\lib"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; IconFilename: "{app}\gymfit.ico"
Name: "{group}\Desinstalar {#MyAppName}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; IconFilename: "{app}\gymfit.ico"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "{cm:LaunchProgram,{#MyAppName}}"; Flags: nowait postinstall skipifsilent
