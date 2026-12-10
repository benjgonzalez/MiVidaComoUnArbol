# Soy Fitzroya – Memorias Vivas de un Alerce Milenario 🌲

> *"Germiné en 1850 en el Parque Nacional Alerce Costero y desde entonces guardo en mis anillos cada lluvia,
> sequía, incendio y primavera. Esta aplicación es para que mis recuerdos no se pierdan."*

Mi proyecto para la EFT de **DSY1102 – Programación Orientada a Objetos**. Es una aplicación de escritorio en
**JavaFX + MySQL** para registrar los recuerdos del alerce y calcular el aporte ecológico de cada uno.

## Qué hace

- Registra recuerdos de tres tipos: **Primavera de Floración**, **Herida de Fuego o Sequía** y **Alianza Micorrízica**.
- Cada recuerdo queda asociado a un **Guardabosques Amigo** (si no existe, se crea al registrar).
- Muestra todo en una tabla, con búsqueda en tiempo real por código, RUT o nombre.
- Permite editar y eliminar (con confirmación) el recuerdo seleccionado.
- Respeta las reglas del caso: máximo 3 recuerdos sin sellar por guardabosques y un límite por tipo
  (10 primaveras, 6 heridas y 3 alianzas).

## Cómo está hecho

Java 17, JavaFX 21, MySQL (XAMPP) y Maven, con arquitectura **MVC** y patrón **DAO / Repository**.
Las vistas las hice en Scene Builder y tienen su propia hoja de estilos. En la carpeta `scripts` están
el script de la base de datos y su modelo entidad-relación.

## Cómo ejecutarlo

1. Abrir XAMPP e iniciar **MySQL**.
2. En phpMyAdmin, importar `scripts/fitzroya_mysql.sql` (crea la base de datos `fitzroya`).
3. Abrir el proyecto en IntelliJ y ejecutar la clase **`Launcher`**.

Autor: Benjamín González – Duoc UC
