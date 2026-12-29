# CINEFALO 0.2.0 - desarrollo
- Instalacion HTTPS de manifiestos Stremio, con limites de tiempo y tamano, sin redirecciones.
- Persistencia local, activacion, orden y eliminacion por URL.
- Eliminados los addons ficticios iniciales.
- Navegacion atras y correccion del import focusable.
- Pendiente: catalogos, autenticacion, reproduccion, configuracion de addons, interfaz movil y TV.
- No compilado: entorno sin Gradle ni Android SDK; el ZIP original tampoco incluye Gradle Wrapper.
- Las URL de addons pueden contener credenciales: almacenamiento local privado sin backup, pero aun no cifrado. No usar tokens sensibles hasta implementar almacenamiento cifrado.
