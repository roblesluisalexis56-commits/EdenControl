# EdenControl

**Sistema de gestión de inventario orientado a objetos**  
Java 21 · Apache NetBeans · StarUML

## Descripción

Aplicación de consola para una mueblería con múltiples ubicaciones. Integra el catálogo, el control de existencias y el historial de movimientos, aplicando los contenidos de programación orientada a objetos de las tres unidades. Los datos de demostración son ficticios y se mantienen en memoria.

## Estado técnico de la Unidad III

| Indicador | Resultado |
| :--- | :--- |
| Clases principales (incluye coordinadora) | 9 |
| Archivos Java (incluye interfaces y auxiliares) | 14 |
| Clases abstractas | 2 |
| Interfaces | 3 |
| Funcionalidades | 15 |
| Clasificadores UML | 12 |
| Relaciones UML | 18 |
| Vistas StarUML | 7 |
| Pruebas aprobadas | 126/126 |
| Controles de correspondencia Java–UML | 261/261 |

## Funcionalidades

| Opción | Función |
| :---: | :--- |
| 01 | Registrar mueble |
| 02 | Consultar catálogo |
| 03 | Buscar mueble por código |
| 04 | Consultar stock por ubicación |
| 05 | Registrar ingreso de unidades y origen |
| 06 | Registrar retiro de unidades y destino |
| 07 | Reporte de stock bajo |
| 08 | Registrar ubicación |
| 09 | Historial de movimientos |
| 10 | Movimientos por producto |
| 11 | Resumen de entradas y salidas |
| 12 | Consultar ubicación especializada |
| 13 | Reporte general del inventario |
| 14 | Consultar operación por número |
| 15 | Configurar stock mínimo |
| 00 | Salir |

## Evolución del proyecto

| Versión | Unidad | Clases principales | Funciones | Pruebas | Contenidos |
| :--- | :--- | ---: | ---: | ---: | :--- |
| [`v1.0`](https://github.com/roblesluisalexis56-commits/EdenControl/tree/v1.0) | I | 4 | 7 | 16 | Fundamentos, encapsulamiento y modelado inicial. |
| [`v2.0`](https://github.com/roblesluisalexis56-commits/EdenControl/tree/v2.0) | II | 9 | 10 | 40 | Asociación, agregación, composición, herencia y sobreescritura. |
| [`v3.0`](https://github.com/roblesluisalexis56-commits/EdenControl/tree/v3.0) | III | 9 | 15 | 126 | Abstracción, interfaces, polimorfismo, casting e integración. |

Las versiones I y II fueron incorporadas retrospectivamente al repositorio para documentar la evolución. Los cambios de la Unidad III se incorporan a partir del producto desarrollado y auditado; los commits de incorporación no representan fechas originales de cada etapa ni atribuyen contribuciones individuales.

## Organización

- `src/edencontrol`: código fuente Java.
- `nbproject`: configuración de NetBeans.
- `uml/EdenControl_UnidadIII.mdj`: modelo editable final.
- `evidencias/UnidadIII`: exportaciones SVG, capturas originales y registros de la Unidad III.
- `verificaciones/UnidadIII`: auditorías técnicas y ejecución independiente.

Los archivos históricos y las etiquetas anteriores se conservan.

## Ejecución

1. Descargar o clonar el repositorio.
2. Abrir la carpeta del repositorio como proyecto en Apache NetBeans.
3. Configurar JDK 21.
4. Ejecutar el proyecto con `F6`.

Para las pruebas, abrir `PruebasInventario.java` y presionar `Shift + F6`. Alternativamente, desde la raíz y con Ant y JDK 21 instalados:

```bash
ant clean jar
java -jar dist/EdenControl_UnidadIII.jar
java -cp dist/EdenControl_UnidadIII.jar edencontrol.PruebasInventario
```

Resultado comprobado: `TOTAL: 126 | CUMPLE: 126 | FALLA: 0`. CP-126 ejecuta 1200 operaciones reproducibles (semilla 20261205): 957 aceptadas, 243 rechazadas correctamente, 615 movimientos y saldo acumulado de 1251 unidades.

## Alcance y limitaciones

Aplicación de consola monohilo, sin base de datos, persistencia, ventas ni transferencias. Las cantidades de cada estado de existencias no se modifican directamente; los objetos asociados no son profundamente inmutables. Los horarios son descriptivos y los precios utilizan `double`. Las pruebas aprobadas no representan una medición de cobertura completa.

## Contexto académico

Universidad Nacional del Santa  
Facultad de Ingeniería  
Escuela Profesional de Ingeniería de Sistemas e Informática  
Programación I — IV ciclo  
Periodo académico 2026-II

## Equipo

- Alejos Mantilla Daira Ariadne
- Castillo Vallejos Adrián Fabrizio
- Gutiérrez de la Cruz José Sebastián
- Purisaca Ramos Johan Jhamir
- Robles Valcárcel Luis Alexis

**Docente:** Dr. Carlos Eugenio Vega Moreno.
