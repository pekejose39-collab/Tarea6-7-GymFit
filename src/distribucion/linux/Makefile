# Makefile para generar el paquete DEB con checkinstall.
# Uso (desde esta carpeta, con el JAR firmado en ../salida):
#   sudo checkinstall --pkgname=gymfit-manager --pkgversion=3.0 \
#        --pkglicense=Propietaria --maintainer="Jose Soto Mantegazza" \
#        --requires="openjdk-21-jre" --default make install

PREFIX = /opt/gymfit-manager

install:
	install -d $(PREFIX)
	install -m 644 ../salida/GymFitManager.jar $(PREFIX)/GymFitManager.jar
	install -m 755 gymfit-manager /usr/bin/gymfit-manager
	install -m 644 gymfit-manager.desktop /usr/share/applications/gymfit-manager.desktop
	install -m 644 gymfit-manager.png /usr/share/pixmaps/gymfit-manager.png

uninstall:
	rm -rf $(PREFIX)
	rm -f /usr/bin/gymfit-manager /usr/share/applications/gymfit-manager.desktop /usr/share/pixmaps/gymfit-manager.png
