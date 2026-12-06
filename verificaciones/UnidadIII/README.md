# Verificación técnica de Unidad III

Los registros de las fases 7 y 9 son documentos históricos de esas revisiones; sus notas de tareas pendientes corresponden al momento de su creación. Posteriormente se confirmó la visualización del MDJ en StarUML y se recibieron las evidencias de NetBeans.

`Pruebas_Compilacion_Independiente.txt` contiene la ejecución nueva realizada al preparar la actualización, tras compilar los 14 archivos con `javac --release 21 -encoding UTF-8 -Xlint:all -Werror` (OpenJDK 21).

El registro `evidencias/UnidadIII/05_Registros/Consola_NetBeans.txt` es parcial (menú inicial); las capturas FUN-01 a FUN-24 respaldan la secuencia funcional. EVD-02 muestra una compilación exitosa de NetBeans con advertencias de marcas temporales/configuración.

126 comprobaciones aprobadas no equivalen a 100 % de cobertura de código. CP-126 incluye 1200 operaciones, no 1200 casos independientes.
