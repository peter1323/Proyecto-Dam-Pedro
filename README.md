# 🏀 NGALAXYSTAR — Gestión de Equipos de Baloncesto

> Proyecto de Fin de Grado · **Desarrollo de Aplicaciones Multiplataforma (DAM)**
> Autor: **Pedro García Vicente**

Aplicación de escritorio en **Java Swing** para gestionar equipos de baloncesto: cada usuario se registra, inscribe su equipo y administra sus jugadores y su entrenador. Funciona **sin internet**: los datos se guardan en el propio ordenador con una base de datos **H2** incluida en la aplicación, a través de **Hibernate**.

---

## ✨ Funcionalidades

| Módulo | Qué hace |
|---|---|
| 🔐 **Registro e inicio de sesión** | Alta de usuarios con validación de email. Las contraseñas se guardan cifradas con **BCrypt**. |
| 📧 **Recuperar contraseña** | Opcional, necesita internet. Si el email existe, genera una contraseña aleatoria segura, la guarda cifrada y la envía por correo (SMTP). |
| 🔑 **Cambiar contraseña** | Desde el dashboard, comprobando antes la contraseña actual. |
| 🏟️ **Equipos** | Inscribir y actualizar el equipo del usuario (nombre, ciudad, estadio y escudo). |
| 👟 **Jugadores** | Inscribir jugadores (nombre y dorsal), elegirlos en una tabla, ponerles foto y actualizarlos o borrarlos. |
| 🧑‍🏫 **Entrenador** | Inscribir, actualizar y borrar el entrenador del equipo, con los colores de la equipación local y visitante. |
| 🏀 **Partidos** | El presidente inscribe los partidos que su equipo juega en casa, con fecha y resultado. |
| 📈 **Estadísticas** | Puntos, rebotes y asistencias de cada jugador en cada partido, con totales y media. |
| 🖨️ **Imprimir o PDF** | Clasificación, partidos y estadísticas, con la impresora o "Microsoft Print to PDF". |
| 🛡️ **Administrador** | Es el primer usuario que se registra. Puede borrar los partidos de cualquier equipo para corregir resultados, poner una contraseña nueva a quien la olvide, sin internet, y nombrar a otros administradores. |
| 🏆 **Clasificación** | Se calcula sola con los partidos: 2 puntos por ganar y 1 por perder. |
| 📊 **Dashboard** | Panel principal con menú lateral, tablas de equipos y jugadores que se pueden ordenar, y un buscador. |
| 🎨 **Interfaz moderna** | Pantalla de carga (*splash*) y tema visual con **FlatLaf**. |

---

## 🛠️ Tecnologías

- **Java 17** + **Swing** (formularios diseñados con NetBeans)
- **Maven** para dependencias y compilación
- **Hibernate 5.6** (ORM con anotaciones JPA)
- **H2**, base de datos incluida en la aplicación (no hay que instalar nada)
- **jBCrypt** para el cifrado de contraseñas
- **JavaMail** para el envío de correos
- **FlatLaf** para el aspecto visual
- **Lombok** para reducir código repetitivo en las entidades
- **JUnit 5** para los tests

---

## 🗂️ Estructura del proyecto

El proyecto sigue el patrón **MVC (Modelo – Vista – Controlador)**:

```
src/main/
├── java/com/mycompany/
│   ├── Modelo/         → Entidades: Usuarios, Equipo, Jugadores, Entrenadores, Partidos, Estadisticas
│   ├── Vista/          → Ventanas Swing: Splash, inicio, Registro, iniciosesion,
│   │                     recuemail, Dashboard y formularios de equipo/jugador/entrenador
│   └── Controlador/    → Lógica y acceso a datos (sqlhelper*, HibernateUtil,
│                         SesionUsuario, ControladorEmail, EmailUtil, ValidadorEmail)
└── resources/
    ├── hibernate.cfg.xml   → Configuración de la conexión a la base de datos
    └── img/                → Imágenes y fondos de la interfaz
```

---

## 🗄️ Base de datos

Se crea sola la primera vez que se abre la aplicación, en la carpeta del usuario de Windows:

```
C:\Users\tu_usuario\NGALAXYSTAR\basededatosbaloncesto.mv.db
```

- **Copia de seguridad:** cierra la aplicación y copia ese archivo.
- Cada ordenador tiene sus propios datos.


```
usuarios (1) ──── (1) equipo (1) ──┬── (N) jugadores
                                   ├── (1) entrenadores
                                   └── (N) partidos (como local o visitante)
```

---

## 🚀 Instalación y ejecución

### Requisitos

- JDK 17 o superior
- Maven 3.8+

### Pasos

1. **Clona el repositorio**
   ```bash
   git clone https://github.com/peter1323/Proyecto-Dam-Pedro.git
   cd Proyecto-Dam-Pedro
   ```

2. **Configura el correo** (opcional, solo para recuperar contraseña y necesita internet) con variables de entorno. No escribas nunca la contraseña en el código:

   | Variable | Valor |
   |---|---|
   | `NGALAXYSTAR_MAIL_USER` | Tu dirección de correo |
   | `NGALAXYSTAR_MAIL_PASSWORD` | Su contraseña (o contraseña de aplicación) |
   | `NGALAXYSTAR_MAIL_HOST` | Opcional. Servidor SMTP, por defecto `smtp-mail.outlook.com` (puerto 587) |

3. **Compila y ejecuta**
   ```bash
   mvn clean package
   java -jar target/trabajointerfaces-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```
   La aplicación arranca desde la clase `com.mycompany.Vista.Splash`.

4. **Ejecuta los tests** (usan una base de datos en memoria, no la tuya)
   ```bash
   mvn test
   ```

5. **Crea la versión para Windows** (lleva Java incluido, quien la use no tiene que instalar nada más)
   ```powershell
   powershell -ExecutionPolicy Bypass -File instalador\crear-instalador.ps1
   ```
   Deja el resultado en `target\instalador`. Con [WiX Toolset 3](https://github.com/wixtoolset/wix3/releases) instalado crea un instalador `.exe`; sin él, una carpeta con el programa listo para copiar.

> 💡 También puedes abrir el proyecto en **NetBeans** o **IntelliJ IDEA** y ejecutar directamente `Splash.java`.

---

## 🔄 Flujo de uso

1. Se muestra la pantalla de carga.
2. El usuario **se registra** (el primero será el administrador) o **inicia sesión** (o recupera su contraseña por email).
3. En el **Dashboard** inscribe su equipo.
4. Añade **jugadores** y un **entrenador**, y puede actualizarlos o borrarlos cuando quiera.

---

## 👤 Autor

**Pedro García Vicente** — Proyecto Fin de Grado DAM
GitHub: [@peter1323](https://github.com/peter1323)
