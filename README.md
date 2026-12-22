# 🏀 NGALAXYSTAR — Gestión de Equipos de Baloncesto

> Proyecto de Fin de Grado · **Desarrollo de Aplicaciones Multiplataforma (DAM)**
> Autor: **Pedro García Vicente**

Aplicación de escritorio en **Java Swing** para gestionar equipos de baloncesto: cada usuario se registra, inscribe su equipo y administra sus jugadores y su entrenador. Los datos se guardan en **MySQL** a través de **Hibernate**.

---

## ✨ Funcionalidades

| Módulo | Qué hace |
|---|---|
| 🔐 **Registro e inicio de sesión** | Alta de usuarios con validación de email. Las contraseñas se guardan cifradas con **BCrypt**. |
| 📧 **Recuperar contraseña** | Si el email existe, genera una contraseña aleatoria segura, la guarda cifrada y la envía por correo (SMTP). |
| 🔑 **Cambiar contraseña** | Desde el dashboard, comprobando antes la contraseña actual. |
| 🏟️ **Equipos** | Inscribir y actualizar el equipo del usuario (nombre, ciudad y estadio). |
| 👟 **Jugadores** | Inscribir jugadores (nombre y dorsal), elegirlos en una tabla y actualizarlos o borrarlos. |
| 🧑‍🏫 **Entrenador** | Inscribir, actualizar y borrar el entrenador del equipo, con los colores de la equipación local y visitante. |
| 🏀 **Partidos** | El presidente inscribe los partidos que su equipo juega en casa, con fecha y resultado. |
| 🏆 **Clasificación** | Se calcula sola con los partidos: 2 puntos por ganar y 1 por perder. |
| 📊 **Dashboard** | Panel principal con menú lateral, tablas de equipos y jugadores que se pueden ordenar, y un buscador. |
| 🎨 **Interfaz moderna** | Pantalla de carga (*splash*) y tema visual con **FlatLaf**. |

---

## 🛠️ Tecnologías

- **Java 17** + **Swing** (formularios diseñados con NetBeans)
- **Maven** para dependencias y compilación
- **Hibernate 5.6** (ORM con anotaciones JPA)
- **MySQL 8** (`mysql-connector-j`)
- **jBCrypt** para el cifrado de contraseñas
- **JavaMail** para el envío de correos
- **FlatLaf** para el aspecto visual
- **Lombok** para reducir código repetitivo en las entidades
- **JUnit 5** y **H2** para los tests

---

## 🗂️ Estructura del proyecto

El proyecto sigue el patrón **MVC (Modelo – Vista – Controlador)**:

```
src/main/
├── java/com/mycompany/
│   ├── Modelo/         → Entidades: Usuarios, Equipo, Jugadores, Entrenadores, Partidos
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

Base de datos **`t_baloncesto`**:

```
usuarios (1) ──── (1) equipo (1) ──┬── (N) jugadores
                                   ├── (1) entrenadores
                                   └── (N) partidos (como local o visitante)
```

<details>
<summary>📜 Script SQL para crear las tablas</summary>

```sql
CREATE DATABASE IF NOT EXISTS t_baloncesto;
USE t_baloncesto;

CREATE TABLE usuarios (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  usuario    VARCHAR(15)  NOT NULL UNIQUE,
  contrasena VARCHAR(255) NOT NULL UNIQUE,
  email      VARCHAR(50)  NOT NULL UNIQUE,
  nombre     VARCHAR(100) NOT NULL,
  apellidos  VARCHAR(100) NOT NULL
);

CREATE TABLE equipo (
  id_equipo     INT AUTO_INCREMENT PRIMARY KEY,
  id_usuario    INT NOT NULL UNIQUE,
  nombre_equipo VARCHAR(50) NOT NULL UNIQUE,
  ciudad        VARCHAR(50) NOT NULL,
  estadio       VARCHAR(50) NOT NULL,
  FOREIGN KEY (id_usuario) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE jugadores (
  idjugador     INT AUTO_INCREMENT PRIMARY KEY,
  idequipo      INT NOT NULL,
  nombrejugador VARCHAR(255) NOT NULL,
  dorsal        INT NOT NULL,
  FOREIGN KEY (idequipo) REFERENCES equipo(id_equipo) ON DELETE CASCADE
);

CREATE TABLE entrenadores (
  id                       INT AUTO_INCREMENT PRIMARY KEY,
  idequipo                 INT NOT NULL UNIQUE,
  nombreCompletoentrenador VARCHAR(255) NOT NULL,
  cLocalColor              VARCHAR(255) NOT NULL,
  cvisitantecolor          VARCHAR(255) NOT NULL,
  FOREIGN KEY (idequipo) REFERENCES equipo(id_equipo) ON DELETE CASCADE
);

CREATE TABLE partidos (
  idpartido       INT AUTO_INCREMENT PRIMARY KEY,
  idlocal         INT  NOT NULL,
  idvisitante     INT  NOT NULL,
  fecha           DATE NOT NULL,
  puntoslocal     INT  NOT NULL,
  puntosvisitante INT  NOT NULL,
  UNIQUE (idlocal, idvisitante, fecha),
  FOREIGN KEY (idlocal) REFERENCES equipo(id_equipo) ON DELETE CASCADE,
  FOREIGN KEY (idvisitante) REFERENCES equipo(id_equipo) ON DELETE CASCADE
);
```

</details>

---

## 🚀 Instalación y ejecución

### Requisitos

- JDK 17 o superior
- Maven 3.8+
- MySQL 8 en ejecución

### Pasos

1. **Clona el repositorio**
   ```bash
   git clone https://github.com/peter1323/Proyecto-Dam-Pedro.git
   cd Proyecto-Dam-Pedro
   ```

2. **Crea la base de datos** con el script SQL de arriba.

3. **Configura la conexión** en `src/main/resources/hibernate.cfg.xml` (usuario y contraseña de tu MySQL):
   ```xml
   <property name="hibernate.connection.url">jdbc:mysql://localhost/t_baloncesto</property>
   <property name="hibernate.connection.username">root</property>
   <property name="hibernate.connection.password">tu_contraseña</property>
   ```

4. **Configura el correo** (solo para recuperar contraseña) con variables de entorno. No escribas nunca la contraseña en el código:

   | Variable | Valor |
   |---|---|
   | `NGALAXYSTAR_MAIL_USER` | Tu dirección de correo |
   | `NGALAXYSTAR_MAIL_PASSWORD` | Su contraseña (o contraseña de aplicación) |
   | `NGALAXYSTAR_MAIL_HOST` | Opcional. Servidor SMTP, por defecto `smtp-mail.outlook.com` (puerto 587) |

5. **Compila y ejecuta**
   ```bash
   mvn clean package
   java -jar target/trabajointerfaces-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```
   La aplicación arranca desde la clase `com.mycompany.Vista.Splash`.

6. **Ejecuta los tests** (usan una base de datos en memoria, no la tuya)
   ```bash
   mvn test
   ```

> 💡 También puedes abrir el proyecto en **NetBeans** o **IntelliJ IDEA** y ejecutar directamente `Splash.java`.

---

## 🔄 Flujo de uso

1. Se muestra la pantalla de carga.
2. El usuario **se registra** o **inicia sesión** (o recupera su contraseña por email).
3. En el **Dashboard** inscribe su equipo.
4. Añade **jugadores** y un **entrenador**, y puede actualizarlos o borrarlos cuando quiera.

---

## 👤 Autor

**Pedro García Vicente** — Proyecto Fin de Grado DAM
GitHub: [@peter1323](https://github.com/peter1323)
