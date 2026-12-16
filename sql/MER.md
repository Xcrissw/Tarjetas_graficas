# Modelo Entidad-Relacion (MER) Normalizado

## Entidad: TarjetaGrafica

Para este caso de negocio se modelo la jerarquia de herencia (TarjetaGrafica
-> TarjetaGamer / TarjetaProfesional / TarjetaCompacta) usando la estrategia
**Single Table Inheritance**: una sola tabla `tarjetas_graficas` con una
columna discriminadora `tipo`, y las columnas propias de cada subtipo
permitiendo NULL cuando no corresponden a esa fila.

Esta decision se tomo porque:
- Las tres subclases comparten casi todos los atributos (marca, modelo,
  memoria, precio, stock, fecha de ingreso).
- Cada subtipo agrega solo 1-2 columnas propias, por lo que separarlas en
  tablas distintas (una estrategia *Class Table Inheritance*) agregaria joins
  innecesarios para un catalogo de este tamano.
- Permite que el DAO ejecute una sola consulta (`listarTodas`) y reconstruya
  el objeto polimorfico correcto en memoria.

### Atributos y dependencias funcionales

| Columna            | Depende de | Notas                                            |
|--------------------|------------|---------------------------------------------------|
| id (PK)            | -          | Clave primaria autogenerada                        |
| tipo               | id         | Discriminador: GAMER / PROFESIONAL / COMPACTA      |
| marca              | id         |                                                     |
| modelo             | id         |                                                     |
| memoria_gb         | id         |                                                     |
| precio_base        | id         |                                                     |
| stock              | id         |                                                     |
| fecha_ingreso       | id         |                                                     |
| iluminacion_rgb    | id         | Solo aplica si tipo = GAMER                        |
| velocidad_reloj    | id         | Solo aplica si tipo = GAMER                        |
| certificacion_isv  | id         | Solo aplica si tipo = PROFESIONAL                  |
| soporta_ecc        | id         | Solo aplica si tipo = PROFESIONAL                  |
| consumo_watts      | id         | Solo aplica si tipo = COMPACTA                     |

Todas las columnas no clave dependen unicamente de la clave primaria `id`
(no hay dependencias transitivas ni parciales), por lo que la tabla cumple
**1FN, 2FN y 3FN**. Los atributos especificos de cada subtipo no generan
anomalias porque conceptualmente pertenecen a la misma entidad (una tarjeta
es de un solo tipo a la vez; no hay redundancia de datos repetidos).

### Diagrama (notacion simple)

```
+-------------------------------+
|        TarjetaGrafica         |
+-------------------------------+
| id            PK              |
| tipo                          |
| marca                         |
| modelo                        |
| memoria_gb                    |
| precio_base                   |
| stock                         |
| fecha_ingreso                  |
|-------------------------------|
| iluminacion_rgb   (si GAMER)      |
| velocidad_reloj   (si GAMER)      |
| certificacion_isv (si PROFESIONAL)|
| soporta_ecc       (si PROFESIONAL)|
| consumo_watts     (si COMPACTA)   |
+-------------------------------+
```

No existen relaciones 1:N o N:M con otras entidades en el alcance actual del
caso de negocio (catalogo de un solo comercio, sin proveedores ni clientes
modelados). Si el equipo decide ampliar el alcance, un siguiente paso natural
seria agregar una entidad `Proveedor` (1:N con TarjetaGrafica).
