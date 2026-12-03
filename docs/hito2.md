# Segundo hito: procesamiento de registros MINEDUC

## 1. Objetivo

Ampliar el prototipo de la primera entrega para procesar los registros
educativos mediante una cola propia, aplicar validaciones y normalización,
almacenar los registros válidos en una lista enlazada y registrar los
errores en una pila propia.

## 2. Continuidad con la primera entrega

Se mantienen el dataset histórico del MINEDUC, sus 23 columnas,
el modelo de datos Java y la lista enlazada implementada inicialmente.

La segunda fase incorpora el siguiente flujo:

CSV → Extract → Cola → Transform → Lista de válidos / Pila de errores

Este desarrollo corresponde al segundo hito de la planificación,
con un avance acumulado esperado del 40 %.

## 3. Componentes utilizados

| Componente | Responsabilidad |
|---|---|
| Extract | Leer el CSV y encolar los registros |
| Cola<RegistroEducativo> | Conservar el orden de llegada FIFO |
| Transform | Validar, normalizar y clasificar los registros |
| ListaEnlazada<RegistroLimpio> | Almacenar los registros válidos |
| Pila<ErrorETL> | Guardar errores en orden LIFO |
| ErrorETL | Conservar fila, clave, categoría y motivo del error |

La cola, la pila y la lista enlazada utilizan nodos propios.

Transform emplea además un HashSet auxiliar para detectar duplicados
y un mapa para contar errores por categoría. Estas colecciones no
reemplazan las estructuras propias del procesamiento.

## 4. Validaciones implementadas

- Presencia de año lectivo, AMIE, institución y provincia.
- Eliminación de espacios externos y espacios repetidos.
- Normalización de AMIE y campos territoriales a mayúsculas.
- Detección de duplicados mediante la clave año lectivo + AMIE.
- Interpretación de enteros y separadores de miles válidos.
- Rechazo de valores numéricos mal formados o fuera de rango.
- Total de estudiantes mayor que cero.
- Subtotales de promovidos, no promovidos y abandono no negativos.
- Comprobación de que los subtotales sumen el total de estudiantes.

La validación de AMIE comprueba su presencia y duplicidad.
No verifica el código contra un catálogo oficial.

## 5. Tratamiento de registros y errores

Cada registro se retira de la cola para ser procesado.

Si cumple las reglas, se convierte en RegistroLimpio y se inserta
en la lista enlazada.

Si incumple alguna regla, se crea un ErrorETL y se apila.
Se registra el primer error encontrado en cada fila.

Solo los registros aceptados reservan su clave. Por ello, una fila
inválida no impide aceptar una corrección posterior con la misma clave.

Al terminar, la cola queda vacía y se conservan los conteos
de procesados, válidos, descartados y errores por categoría.

## 6. Correcciones realizadas

- Evitar que un valor como 1.5 sea interpretado como 15.
- Rechazar separadores de miles incorrectos, como 1..000.
- Evitar desbordamientos al sumar los contadores de estudiantes.
- Permitir una fila corregida después de una fila inválida.
- Mantener la normalización independiente del idioma del equipo.

## 7. Pruebas y resultados

Se compiló el código y se ejecutó verificar_hito2.ps1.

| Grupo de pruebas | Correctas | Fallidas |
|---|---:|---:|
| PruebasHito1 | 15 | 0 |
| PruebasBloque1 | 18 | 0 |
| PruebasTransform | 8 | 0 |
| PruebasHito2Validaciones | 14 | 0 |
| Total | 55 | 0 |

Resultados de los archivos de entrada:

| Dataset | Procesados | Válidos | Descartados |
|---|---:|---:|---:|
| Muestra inicial | 30 | 30 | 0 |
| Muestra con errores | 14 | 8 | 6 |
| Histórico MINEDUC | 286111 | 286111 | 0 |

La ausencia de descartados en el histórico corresponde a las reglas
implementadas; no certifica la exactitud de todos los datos de origen.

## 8. Ejecución de las pruebas

Desde PowerShell, en la carpeta principal del proyecto:

powershell -ExecutionPolicy Bypass -File .\verificar_hito2.ps1

El script compila las clases y ejecuta las cuatro pruebas.
Si ocurre un fallo, detiene la verificación.

## 9. Conclusión

El segundo hito permite procesar los registros del MINEDUC mediante
estructuras propias, separar registros válidos e inválidos y conservar
información sobre los errores.

Las pruebas verifican la continuidad del primer prototipo y el
funcionamiento de la cola, la transformación, la lista y la pila.