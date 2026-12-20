#!/bin/sh
# Alternativa a checkinstall: construye el DEB con dpkg-deb.
# Uso (desde esta carpeta, con el JAR firmado en ../salida):  sh construir-deb.sh
set -e
PKG=gymfit-manager_3.0_amd64
rm -rf "$PKG"
mkdir -p "$PKG/DEBIAN" "$PKG/opt/gymfit-manager" "$PKG/usr/bin" \
         "$PKG/usr/share/applications" "$PKG/usr/share/pixmaps"
cp ../salida/GymFitManager.jar "$PKG/opt/gymfit-manager/"
install -m 755 gymfit-manager "$PKG/usr/bin/gymfit-manager"
cp gymfit-manager.desktop "$PKG/usr/share/applications/"
cp gymfit-manager.png "$PKG/usr/share/pixmaps/"
cat > "$PKG/DEBIAN/control" <<CTRL
Package: gymfit-manager
Version: 3.0
Section: misc
Priority: optional
Architecture: amd64
Depends: openjdk-21-jre | java21-runtime
Maintainer: Jose Soto Mantegazza
Description: GymFit Manager - alta y gestion de socios
 Aplicacion JavaFX para la recepcion de los gimnasios GymFit.
CTRL
dpkg-deb --root-owner-group --build "$PKG"
echo "Paquete creado: $PKG.deb"
