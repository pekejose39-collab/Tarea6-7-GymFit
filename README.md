# GymFit Manager · Distribución de la aplicación

**Alumno:** Jose Soto Mantegazza  
**Módulo:** Desarrollo de Interfaces · 2.º DAM · Tarea de distribución  
**Versión:** 3.0

Prototipo en **JavaFX 21 + FXML** de la pantalla «Alta de socio» de GymFit, rediseñada en la Tarea 6-7. En esta tarea se distribuye: JAR ejecutable firmado, `.exe` con Launch4j, instalador con asistente de Inno Setup y paquete `.deb` para Linux.

## Descargas

| Archivo | Enlace |
|---|---|
| Instalador para Windows | [GymFitManager-3.0-Setup.exe](https://github.com/pekejose39-collab/Tarea6-7-GymFit/releases/download/v3.0/GymFitManager-3.0-Setup.exe) |
| JAR ejecutable firmado | [GymFitManager.jar](https://github.com/pekejose39-collab/Tarea6-7-GymFit/releases/download/v3.0/GymFitManager.jar) |
| Paquete para Debian/Ubuntu | [gymfit-manager_3.0_amd64.deb](https://github.com/pekejose39-collab/Tarea6-7-GymFit/releases/download/v3.0/gymfit-manager_3.0_amd64.deb) |
| Todas las versiones | [Releases](https://github.com/pekejose39-collab/Tarea6-7-GymFit/releases) |

**Requisito:** Java 21 (JRE) o superior. En Windows se descarga de [Adoptium Temurin 21](https://adoptium.net/es/temurin/releases/?version=21). En Ubuntu, el paquete `.deb` lo instala como dependencia (`openjdk-21-jre`).

---

## 1. JAR ejecutable

El JAR se genera con Maven y el plugin **maven-shade-plugin** (ver `pom.xml`). Lleva dentro:

- Las clases compiladas de `es.gymfit`.
- Los recursos `alta-socio.fxml` y `estilos.css`.
- Las librerías de JavaFX 21 (`javafx-base`, `javafx-graphics`, `javafx-controls`, `javafx-fxml`) con sus nativos de **Windows y Linux**, así que el mismo JAR funciona en los dos sistemas.

**Clase con el método `main`:** `es.gymfit.Launcher`. Se indica en el `MANIFEST.MF` como `Main-Class`. Es una clase intermedia que llama a `App.main()`: un JAR con JavaFX dentro no arranca si la `Main-Class` extiende de `Application`.

```bash
mvn clean package          # genera target/GymFitManager.jar
java -jar target/GymFitManager.jar
```

## 2. Firma digital con jarsigner

```bash
# Crear el keystore y el par de claves (solo una vez)
keytool -genkeypair -alias gymfit -keyalg RSA -keysize 2048 -validity 365 -keystore %USERPROFILE%\gymfit-keystore.jks

# Firmar el JAR
jarsigner -keystore %USERPROFILE%\gymfit-keystore.jks distribucion\salida\GymFitManager.jar gymfit

# Verificar la firma
jarsigner -verify -verbose -certs distribucion\salida\GymFitManager.jar
```

El script `distribucion/firmar-jar.bat` hace los tres pasos.

| Concepto | Qué es |
|---|---|
| **Keystore** | Archivo protegido con contraseña (aquí `gymfit-keystore.jks`) que guarda las claves privadas y los certificados. Es la «caja fuerte» de la firma. Si alguien lo consigue junto con su contraseña, puede firmar en tu nombre. |
| **Alias** | Nombre con el que se identifica una entrada (un par de claves y su certificado) dentro del keystore. Aquí es `gymfit`. Un keystore puede tener varios alias. |
| **Archivo `.SF`** (*Signature File*) | Archivo que jarsigner añade en `META-INF/` (aquí `GYMFIT.SF`). Contiene el resumen (hash SHA-256) de cada archivo del JAR y del `MANIFEST.MF`. Si alguien modifica un archivo, el hash ya no coincide y la verificación falla. |
| **Archivo `.DSA`** (o `.RSA`) | Bloque de firma, también en `META-INF/`. Contiene la firma digital del `.SF`, hecha con la clave privada, y el certificado con la clave pública para comprobarla. Con clave DSA se llama `.DSA`; con clave RSA, como aquí, se llama `.RSA`. Su función es la misma. |

> **Seguridad:** el keystore se guarda fuera del repositorio (`%USERPROFILE%`), y `.gitignore` excluye `*.jks`, `*.keystore` y `*.p12`. Ninguna contraseña aparece en el repositorio.

## 3. Ejecutable EXE con Launch4j

Configuración en `distribucion/launch4j/gymfit-launch4j.xml`:

| Pestaña | Valor |
|---|---|
| Basic → Output file | `distribucion\salida\GymFitManager.exe` |
| Basic → Jar | `GymFitManager.jar` (con *Don't wrap the jar*: el JAR va junto al .exe) |
| Basic → Icon | `distribucion\icono\gymfit.ico` |
| Header → Header type | **GUI** |
| JRE → Min JRE version | **21** |
| Version Info | 3.0 · GymFit Manager · Jose Soto Mantegazza |

![Launch4j](capturas-distribucion/01-launch4j.png)

## 4. Instalador con Inno Setup

Script en `distribucion/inno/GymFitManager.iss`:

- Copia `GymFitManager.exe`, el JAR firmado (con JavaFX dentro) y el icono.
- Instala en `C:\Program Files\GymFit Manager` y deja **elegir otra ruta**.
- Muestra la **licencia** (`distribucion/LICENCIA.txt`) y la barra de **progreso**.
- Crea un acceso en el menú Inicio, opcionalmente otro en el escritorio, y un desinstalador.

Salida: `distribucion/instalador/GymFitManager-3.0-Setup.exe`

| Bienvenida y licencia | Ruta de instalación | Progreso | Fin |
|---|---|---|---|
| ![](capturas-distribucion/02-asistente-licencia.png) | ![](capturas-distribucion/03-asistente-ruta.png) | ![](capturas-distribucion/04-asistente-progreso.png) | ![](capturas-distribucion/05-asistente-fin.png) |

## 5. Paquete Linux (.deb)

Archivos en `distribucion/linux/`. Con **checkinstall**, que usa el `Makefile` de esa carpeta:

```bash
cd distribucion/linux
sudo checkinstall --pkgname=gymfit-manager --pkgversion=3.0 \
     --pkglicense=Propietaria --maintainer="Jose Soto Mantegazza" \
     --requires="openjdk-21-jre" --default make install
```

checkinstall ejecuta `make install`, registra qué archivos se copian y con eso genera `gymfit-manager_3.0-1_amd64.deb`. También se puede construir con `dpkg-deb` mediante `sh construir-deb.sh`.

El paquete instala el JAR en `/opt/gymfit-manager/`, el comando `gymfit-manager` en `/usr/bin/` y un acceso en el menú de aplicaciones.

| Acción | Comando |
|---|---|
| Instalar | `sudo dpkg -i gymfit-manager_3.0_amd64.deb` (si faltan dependencias: `sudo apt-get install -f`) |
| Ejecutar | `gymfit-manager` |
| Desinstalar (deja la configuración) | `sudo apt-get remove gymfit-manager` |
| Limpiar la caché de paquetes descargados | `sudo apt-get clean` |
| Purgar (desinstala y borra la configuración) | `sudo apt-get purge gymfit-manager` |

## 6. Distribución y prueba en un equipo limpio

El instalador, el JAR firmado y el `.deb` están publicados en [GitHub Releases](https://github.com/pekejose39-collab/Tarea6-7-GymFit/releases).

Prueba en una máquina virtual con Windows 11 recién instalado, con Java 21 (Temurin) como único programa añadido:

| La aplicación arranca tras instalar | Aparece en Aplicaciones instaladas | Desinstalación completada |
|---|---|---|
| ![](capturas-distribucion/06-app-arranca.png) | ![](capturas-distribucion/07-aplicaciones-instaladas.png) | ![](capturas-distribucion/08-desinstalado.png) |

---

## Estructura del proyecto

```
src/main/java/es/gymfit/
  App.java, AltaSocioController.java, Socio.java
  Launcher.java               → Main-Class del JAR ejecutable
src/main/resources/es/gymfit/
  alta-socio.fxml, estilos.css
distribucion/
  firmar-jar.bat              → crea el keystore, firma y verifica el JAR
  LICENCIA.txt                → licencia que muestra el instalador
  icono/gymfit.ico
  launch4j/gymfit-launch4j.xml
  inno/GymFitManager.iss
  linux/                      → Makefile (checkinstall), construir-deb.sh, lanzador y .desktop
  salida/                     → GymFitManager.jar firmado + GymFitManager.exe
  instalador/                 → GymFitManager-3.0-Setup.exe
capturas-distribucion/        → capturas del proceso
docs/
  DI_T67_Soto_Mantegazza_Jose.pdf   → evaluación heurística de la Tarea 6-7
```

## Ejecutar desde el código (desarrollo)

```bash
mvn clean javafx:run
```

Realizado por Jose Soto Mantegazza.
