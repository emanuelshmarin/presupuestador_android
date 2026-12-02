Presupuestador

Sistema de gestión para electricistas que permite administrar clientes, listas de precios personalizadas y generar presupuestos de forma sencilla.

Características actuales

Gestión de presupuestos:creación, edición, y filtros por cliente o numero.
Gestión de clientes: fichas con datos de contacto.
Lista de precios: catálogo que puede personalizarse.
Configuración: elimiacion de cuenta y cierre de sesión.

Tecnologías utilizadas

Back: PHP.
Base de datos: MySQL.
Aplicación móvil: Android (Java).
Autenticación: Firebase Authentication.
Servidor: Railway.

Estructura del proyecto

La aplicación se desarrolló en Android Studio complementando la versión Web y compartiendo API y base de datos.

Servicio cloud Firebase Authentication

Se integró Firebase Authentication para gestionar el registro y el inicio de sesión mediante email y contraseña. 

Principales endpoints: `registro.php`, `login.php`, `logout.php`, `usuarios.php`, `clientes.php`, `presupuestos.php`, `precios.php`, `categorias.php` y `unidades.php`.

Ejecucion

El backend y la base de datos se encuentran desplegados en Railway y se encuentran funcional.

Próximas mejoras 

Carga automática de una lista de precios actualizada cada cierto tiempo.
Automatización del envío de presupuestos por WhatsApp, con creacion de un PDF y un mensaje personalizado.
Posibilidad de utilizar distintos precios para presupuestar oficios distintos: plomeria, gasista, etc.

