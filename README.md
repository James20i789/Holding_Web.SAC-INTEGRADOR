# Holding Web S.A.C. — Proyecto Integrador

Holding Web es un sistema web de ventas para el restaurante y pollería **El Batán**. Reúne en una misma aplicación el menú y el carrito del cliente, las comandas del personal, la recepción de pedidos, el seguimiento en cocina y la administración del catálogo y las ventas.

## Funciones por rol

El [inicio de sesión](Holding_Web/web/index.html) dirige al usuario a la vista asociada con su rol. El [formulario de registro](Holding_Web/web/pages/FormularioRegistro.html) permite crear cuentas de cliente.

| Rol | Qué puede hacer | Vista |
| --- | --- | --- |
| Cliente | Buscar productos por nombre o categoría, revisar la disponibilidad, armar un carrito y registrar un pedido. | [Menú](Holding_Web/web/pages/VistaCliente.html) |
| Mozo | Armar comandas, registrar la mesa, el tipo de servicio y el método de pago, y consultar el historial de pedidos. | [Panel de mozo](Holding_Web/web/pages/VistaMozo.html) |
| Delivery | Revisar los pedidos nuevos y aceptarlos para cocina o rechazarlos. | [Panel de delivery](Holding_Web/web/pages/VistaDelivery.html) |
| Cocina | Consultar los pedidos pendientes, en preparación y listos, ver su detalle e imprimir comandas. | [Panel de cocina](Holding_Web/web/pages/VistaCocina.html) |
| Administrador | Gestionar productos, categorías e imágenes, revisar existencias y consultar ventas e ingresos. | [Panel de administración](Holding_Web/web/pages/VistaAgregarProducto.html) |

El rol `cajero` también se dirige a la vista del menú al iniciar sesión.

### Cómo se procesa un pedido

1. El cliente o el mozo confirma el pedido. El sistema guarda la venta y sus líneas, y descuenta el stock en una sola transacción. Si falta stock, la transacción se revierte.
2. El pedido se registra como `nuevo`. El panel de delivery lo acepta y lo pasa a `pendiente`, o lo marca como `rechazado`.
3. Cocina consulta los pedidos aceptados y los cambia a `preparando` y luego a `listo`.

## Tecnologías y estructura

| Componente | Tecnología |
| --- | --- |
| Backend | Java 17, Servlets 4.0 (`javax.servlet`), sesiones HTTP y respuestas JSON con apoyo de Gson. |
| Base de datos | MySQL, JDBC y MySQL Connector/J. |
| Interfaz | HTML, CSS, JavaScript, Bootstrap 5, Bootstrap Icons y SweetAlert2. |
| Compilación y despliegue | Proyecto web de Apache NetBeans con Apache Ant. El artefacto de despliegue es `Holding_Web.war`. |

| Ruta | Contenido |
| --- | --- |
| [`Holding_Web/src/java/controller/`](Holding_Web/src/java/controller) | Servlets de la aplicación y filtro de sesión. |
| [`Holding_Web/src/java/Modelos/`](Holding_Web/src/java/Modelos) | Entidades como usuario, producto, categoría, venta y detalle de venta. |
| [`Holding_Web/src/java/Interface/`](Holding_Web/src/java/Interface) y [`Dao/IMPL/`](Holding_Web/src/java/Dao/IMPL) | Contratos e implementaciones de acceso a datos. |
| [`Holding_Web/src/java/Util/`](Holding_Web/src/java/Util) | Conexión a MySQL y utilidades de JSON y contraseñas. |
| [`Holding_Web/web/`](Holding_Web/web) | Vistas, scripts, hojas de estilo, imágenes y configuración web. |
| [`Holding_Web/nbproject/`](Holding_Web/nbproject) y [`build.xml`](Holding_Web/build.xml) | Configuración del proyecto, dependencias y tareas de Ant. |
| [`Holding_Web/test/`](Holding_Web/test) | Prueba manual de conexión a MySQL. |
| [`Holding_Web/dist/`](Holding_Web/dist) | Archivo WAR versionado para desplegar. |

## Instalación local

### 1. Preparar el entorno

Usa **JDK 17**, **Apache Tomcat 9** y **MySQL 8**. Tomcat 9 es compatible con los imports `javax.servlet` que usa este proyecto. Para recompilar desde el código fuente, instala un Apache NetBeans compatible con Java 17.

```bash
git clone https://github.com/James20i789/Holding_Web.SAC-INTEGRADOR.git
cd Holding_Web.SAC-INTEGRADOR
```

### 2. Configurar MySQL

- Importa un respaldo compatible del esquema `el_batan`. El repositorio no incluye el script SQL ni un respaldo para inicializarlo.
- El flujo principal utiliza las tablas `rol`, `usuario`, `categoria`, `producto`, `venta` y `detalle_venta`. Las consultas de referencia están en los [DAO](Holding_Web/src/java/Dao/IMPL).
- Revisa el servidor, el puerto, el esquema y las credenciales de tu entorno en [`ConexionBD.java`](Holding_Web/src/java/Util/ConexionBD.java). El destino JDBC actual es `localhost:3306/el_batan`. Si modificas esos valores, vuelve a compilar para que se apliquen al WAR.
- Usa cuentas de prueba para administración, mozo, cocina y delivery. El registro público asigna el rol de cliente y espera que exista con el identificador `5` en la base de datos.

### 3. Compilar y desplegar

**Desde el código fuente**

1. En NetBeans, abre la carpeta `Holding_Web/` como proyecto y asocia tu instalación de Tomcat 9.
2. Corrige las referencias a bibliotecas en las propiedades del proyecto. La configuración contiene rutas de Windows del entorno original. Puedes copiar los JAR de [`Holding_Web/build/web/WEB-INF/lib/`](Holding_Web/build/web/WEB-INF/lib) a una carpeta local antes de ejecutar la limpieza y reasignar las referencias a esas copias.
3. Ejecuta **Clean and Build**. El archivo generado quedará en `Holding_Web/dist/Holding_Web.war`.

**Despliegue en Tomcat**

Copia `Holding_Web.war` a la carpeta `webapps/` de Tomcat e inicia el servidor. Conserva el nombre del archivo para que el contexto sea `/Holding_Web`, que es la ruta usada por los scripts de la interfaz.

Con el WAR recién compilado y el puerto predeterminado de Tomcat, abre [http://localhost:8080/Holding_Web/](http://localhost:8080/Holding_Web/).

El [WAR versionado](Holding_Web/dist/Holding_Web.war) corresponde a una compilación anterior. Apunta a `localhost:3306/holding_web` y busca la página de bienvenida en `pages/index.html`. Para trabajar con la versión documentada y el esquema `el_batan`, genera un WAR desde el código fuente.

## Rutas principales de la API

Todas las rutas usan el prefijo `/Holding_Web`. El inicio de sesión establece la sesión HTTP que usan los paneles.

| Método | Ruta | Operación |
| --- | --- | --- |
| `POST` | `/api/login` | Iniciar sesión. |
| `GET` | `/api/sesion` · `/api/logout` | Consultar la sesión activa o cerrarla, respectivamente. |
| `POST` | `/api/usuarios/registrar` · `/api/usuarios/check` | Registrar un cliente o verificar si un correo está registrado. |
| `GET` · `DELETE` | `/api/usuarios` | Listar usuarios o eliminar una cuenta desde la administración. |
| `GET` · `POST` · `PUT` · `DELETE` | `/api/categorias` | Listar, crear, editar o eliminar categorías. |
| `GET` · `POST` · `DELETE` | `/api/productos` | Consultar el catálogo, guardar un producto con sus datos e imagen o eliminarlo. |
| `GET` · `POST` · `PUT` | `/api/ventas` | Consultar ventas, registrar un pedido o actualizar su estado. |

## Verificación manual

1. Ejecuta [`testConection.java`](Holding_Web/test/testConection.java) desde NetBeans para comprobar la conexión JDBC.
2. Abre la página de inicio y comprueba que puedas registrarte como cliente, iniciar sesión y consultar el menú.
3. Crea una categoría y un producto con stock desde administración. Registra un pedido desde el menú o el panel de mozo y verifica que se descuente la cantidad pedida.
4. Acepta el pedido en el panel de delivery y actualízalo en cocina hasta marcarlo como listo. Confirma que la venta figure en el panel de administración.

## AUTOR DEL REPOSITORIO

<table>
  <tr>
    <td align="center" valign="middle" width="120">
      <a href="https://github.com/James20i789"><img src="https://avatars.githubusercontent.com/u/197356014?v=4" width="92" height="92" alt="Avatar de James Rios"></a>
    </td>
    <td valign="middle">
      <strong><code> JamesRios</code></strong><br>
     Programador en formación <strong> | Desarrollo del restaurante - Holding Web S.A.C. </strong>.
      <br><br>
      <a href="https://github.com/James20i789">@James20i789</a> · <a href="https://www.instagram.com/jamechouu.rs__/">Instagram</a> · <a href="https://web.facebook.com/james.alfredo.3979489/">Facebook</a>
    </td>
  </tr>
</table>

<sub>© 2026 James Rios</sub>
