# Dialekta para Android · Edición local

## Instalar y entrar

1. Instala el APK de prueba en tu celular o arrástralo al emulador de Android Studio. Para compilarlo tú mismo, abre la carpeta **Dialekta** que contiene `settings.gradle.kts`, sincroniza el proyecto y ejecuta **Run ▶ app**.
2. Pulsa **Iniciar sesión** y entra con la cuenta inicial del administrador.

| Cuenta inicial | Correo | Contraseña |
| --- | --- | --- |
| Administrador | `admin@dialekta.edu.mx` | `DialektaAdmin2026!` |

3. En **Equipo editorial**, pulsa **Editar** junto a tu cuenta para personalizar la contraseña de esa instalación. Desde **Añadir cuenta** puedes crear otros administradores.
4. Para entrar como estudiante, cierra sesión y usa **Crear cuenta** en la bienvenida. El registro público siempre asigna el rol de estudiante. El acceso de invitado conserva la ruta de aprendizaje.

## Probar el CRUD sin conexión

- En **Gestión de Módulos → Crear nuevo módulo**, escribe un título y descripción. Agrega una lección y guarda el borrador.
- Vuelve al catálogo. Busca el título y abre **Editar**. Puedes cambiar los datos, reordenar lecciones, adjuntar imágenes o audios y probar los ejercicios.
- Pulsa **Publicar módulo**. Cierra sesión y entra como estudiante en ese mismo dispositivo para ver la lección en **Inicio**.
- Vuelve como administrador, elimina el módulo de prueba y confirma la baja. Abre otra vez la app para comprobar que la eliminación se conservó.

## Datos incluidos

En el primer acceso, SQLite carga **23 módulos y 168 lecciones** del respaldo. Los cambios se guardan en la base privada de Android. Las imágenes y los audios nuevos se guardan en el almacenamiento privado. La app instalada funciona en modo avión y no requiere IP, Apache, PHP ni MySQL Workbench.

Cada dispositivo tiene sus propias cuentas, módulos y publicaciones. Borrar los datos de la aplicación o desinstalarla elimina los cambios locales. Si ya tenías Dialekta instalada, Android requiere la misma firma para actualizarla y conservar los datos. El perfil en sesión debe autenticarse de nuevo al pasar de la versión con servidor a la local.

### Usar las otras cuentas del respaldo

El archivo privado `cuentas_del_respaldo.json` del proyecto contiene las otras tres cuentas administrativas y una de estudiante con sus hashes. Está fuera del APK. Para incorporarlas, copia el JSON al dispositivo, inicia sesión como administrador y abre **Equipo editorial → Importar cuentas del respaldo**. Selecciona el archivo. Después se puede entrar con las contraseñas que tenían en el respaldo. Al repetir la importación se conservan las cuentas y contraseñas que ya están en el dispositivo.

La recuperación por correo y el inicio de sesión con Google no están habilitados en esta edición. Un administrador puede modificar la contraseña de otra cuenta administrativa desde **Equipo editorial**.

## Compilación

El proyecto usa **AGP 9.3.0**, **Gradle 9.5.0** y el SDK 37. Se compiló con JDK 21. La primera sincronización de Android Studio puede necesitar Internet para descargar las herramientas de desarrollo. El APK permite probar la aplicación directamente.
