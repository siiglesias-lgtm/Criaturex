# Criaturex

Aplicacion de escritorio desarrollada para administrar
las criaturas de un santuario, organizadas por habitat: Bosque, Montana y Playa.
La informacion se almacena en una base de datos MySQL

Evaluacion Final Transversal - DSY1102
Seccion 015V - Grupo 3

## Integrantes

| Nombre | Correo |
| Sebastian Iglesias | si.iglesias@duocuc.cl |
| Bastian Levenier | ba.levenier@duocuc.cl |

## Requisitos
- JDK 22
- Maven 3.9 o superior
- MySQL Server 8.0
## Estructura del proyecto

Criaturex/
  src/main/java/cl/duoc/
    App.java
    Launcher.java
    conexion/
    controller/
    dao/
    model/
    repository/
  src/main/resources/cl/duoc/view/    archivos FXML
  script/criaturex_mysql.sql
  pom.xml
  README.md

## Base de datos

1. Abrir MySQL Workbench o la consola de MySQL.
2. Ejecutar el script script/criaturex_mysql.sql:

   mysql -u root -p < script/criaturex_mysql.sql

El script crea la base criaturex, las tablas tipo_habitat y criatura,
y carga tres registros de ejemplo.

### Modelo de datos

- tipo_habitat: catalogo de habitats (1 Bosque, 2 Montana, 3 Playa).
- criatura: registro principal, con clave foranea hacia tipo_habitat.

Restricciones principales:

- UNIQUE (id_habitat, nombre, tipo_animal): el nombre no se repite dentro
  del mismo habitat y tipo de animal.
- CHECK (peso > 0): el peso debe ser mayor que cero.
- CHECK de adaptacion: cada habitat admite solo su columna propia
  (alimentacion, rol o respiracion).

## Funcionalidad

- Menu principal con acceso a los tres habitats.
- Registro, edicion y eliminacion de criaturas.
- Tabla con el listado de cada habitat mediante ObservableList.
- Validacion del formulario: campos obligatorios, peso numerico y nombre
  duplicado segun habitat y tipo.
- Persistencia en MySQL con PreparedStatement.
- Navegacion entre vistas con un repositorio compartido.

## Arquitectura

controller  ->  repository  ->  dao  ->  MySQL

- model: jerarquia de criaturas. Criatura es abstracta e implementa la
  interfaz EnPeligroExtincion. Bosque, Montana y Playa heredan de ella
  y sobrescriben calcularPoder() y getDescripcionAdaptacion().
- dao: acceso a datos mediante JDBC y PreparedStatement.
- repository: capa intermedia utilizada por los controladores.
- controller: logica de cada vista JavaFX.

## Repositorio

https://github.com/siiglesias-lgtm/Criaturex
