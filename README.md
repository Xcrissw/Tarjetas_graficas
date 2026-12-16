# Catalogo de Tarjetas Graficas — Examen Transversal

Aplicacion de escritorio en Java que integra los aprendizajes de las tres
experiencias del modulo: POO con herencia/polimorfismo (EA1), interfaz
grafica MVC con JavaFX (EA2), y persistencia con DAO/Repository sobre MySQL
(EA3).

## Estructura del proyecto

```
src/main/java/
  modelo/        -> TarjetaGrafica (abstracta), RequiereFuente (interfaz),
                     TarjetaGamer, TarjetaProfesional, TarjetaCompacta
  dao/           -> TarjetaDAO (contrato) y TarjetaDAOImpl (JDBC)
  repository/    -> TarjetaRepository (logica de negocio + colecciones)
  controlador/   -> Main (entry point), MainController, FormularioController
  util/          -> ConexionBD (conexion JDBC)
src/main/resources/vista/
  vista_principal.fxml, vista_formulario.fxml
sql/
  script_bd.sql  -> crea la base de datos y la tabla
  MER.md         -> modelo entidad-relacion normalizado y su justificacion
```

## Requisitos

- JDK 17+
- Maven 3.9+ (NetBeans trae uno embebido; tambien puedes abrir el proyecto
  directamente con "Open Project" porque es un proyecto Maven estandar)
- MySQL 8+ corriendo localmente

## Puesta en marcha

1. Ejecuta `sql/script_bd.sql` en tu MySQL (crea la base `tienda_tarjetas`,
   la tabla y datos de ejemplo).
2. Ajusta usuario/clave en `src/main/java/util/ConexionBD.java` si no usas
   `root` sin clave.
3. Abre el proyecto en NetBeans (File > Open Project, selecciona la carpeta)
   o ejecuta desde consola:
   ```
   mvn clean javafx:run
   ```

## Flujo de trabajo con Git (requisito de la evaluacion)

El repositorio debe ser publico y reflejar el trabajo de ambos integrantes.
Sugerencia de flujo:

```bash
# 1. Uno de los integrantes crea el repo e inicializa
git init
git add .
git commit -m "Estructura inicial del proyecto: modelo y POM"
git branch -M main
git remote add origin https://github.com/<usuario>/<repo>.git
git push -u origin main

# 2. Cada integrante clona el repo con SU propia cuenta
git clone https://github.com/<usuario>/<repo>.git

# 3. Trabajar siempre en una rama de desarrollo, nunca directo en main
git checkout -b feature/interfaz-grafica
# ... hacer cambios, commits normales ...
git add .
git commit -m "Agrega vista principal y controlador MVC"
git push -u origin feature/interfaz-grafica

# 4. Al terminar la funcionalidad, fusionar a main (Pull Request o merge local)
git checkout main
git merge feature/interfaz-grafica
git push origin main
```

Repite el paso 3 para cada funcionalidad grande (por ejemplo:
`feature/persistencia-dao`, `feature/formulario-crud`). Lo importante para
la rubrica es que **ambos integrantes tengan commits propios** desde sus
cuentas y que exista **al menos una rama adicional a main, fusionada al
finalizar**.

## Indicadores de logro cubiertos por este esqueleto

- Herencia y polimorfismo: `TarjetaGrafica` abstracta + 3 subclases con
  `calcularPrecioFinal()` sobreescrito.
- Interfaces: `RequiereFuente`, implementada solo por Gamer y Profesional.
- Colecciones: `TarjetaRepository` arma listas filtradas (stock bajo, las
  que requieren fuente) y totales (valor de inventario, fuente total).
- MVC: vistas FXML separadas de los controladores; los controladores solo
  hablan con `TarjetaRepository`, nunca con el DAO.
- DAO/Repository + BD relacional: `TarjetaDAO` (contrato) /
  `TarjetaDAOImpl` (JDBC con `PreparedStatement`, sin concatenar SQL) /
  `TarjetaRepository` (lo unico que usa el controlador).

## Pendiente para el equipo

- Revisar que el caso de negocio (catalogo de tarjetas graficas) sea
  aprobado por el/la docente antes de seguir desarrollando.
- Ajustar precios, atributos y reglas de negocio si el caso aprobado difiere.
- Agregar validaciones adicionales y manejo de errores en la UI si el
  equipo quiere pulir la experiencia de usuario.
- Escribir pruebas o al menos probar manualmente cada operacion CRUD antes
  de la evaluacion (recuerden: si la app no compila o no conecta a la BD,
  la nota es minima automatica).
