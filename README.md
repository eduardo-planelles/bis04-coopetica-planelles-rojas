# bis04-coopetica-planelles-rojas

**Curso:** BIS04 Programación II · Universidad Latina de Costa Rica

| Integrante | Carné |
|---|---|
| Eduardo Planelles Ramirez |


## Descripción
CoopeTica R.L. es una cooperativa de ahorro y crédito con varias sucursales. El sistema está hecho en NetBeans (utilizando JFrame Form para la ventana principal y JPanel Form para cada módulo). Registra sucursales, asociados y sus aportes, cuentas de ahorro y corrientes, préstamos con su plan de cuotas y los parámetros (tasas y límites). También genera reportes que se pueden guardar en un archivo. Los datos se guardan en archivos de texto dentro de `datos/`.

## Requisitos
- **JDK 26** (el que trae Apache NetBeans).
- Apache NetBeans (proyecto Ant).

## Cómo ejecutarlo
1. `git clone git@github.com:eduardo-planelles/bis04-coopetica-planelles-rojas.git`
2. En NetBeans: **File > Open Project** y escoger la carpeta clonada.
3. Revisar que el proyecto use el JDK 26 (**Properties > Libraries > Java Platform**).
4. **Run Project** (F6). Se abre la ventana principal (`coopetica.presentacion.FormPrincipal`).

## Estado del proyecto
| Módulo | Estado |
|---|---|
| Sucursales | Completo |
| Asociados y aportes | Completo |
| Cuentas (ahorro y corriente) | Completo |
| Préstamos y cuotas | Completo |
| Parámetros (tasas y límites) | Completo |
| Reportes (5, se guardan en archivo) | Completo |

**Las 6 reglas de negocio:** se cumplen todas.
1. Un asociado pertenece a una sola sucursal.
2. Un asociado tiene un solo préstamo activo.
3. Si un préstamo se anula, sus cuotas se anulan.
4. No se aceptan depósitos ni retiros de monto cero o negativo.
5. No se registran dos asociados con la misma cédula.
6. La cédula y el número de asociado no cambian (no tienen setter).

## Formato de los archivos de datos
Archivos de texto en `datos/`, un registro por línea y los campos separados por coma (por eso no se aceptan comas en los datos).

| Archivo | Campos | Ejemplo |
|---|---|---|
| `sucursales.txt` | código, nombre, activa (SI/NO) | `S01,San Jose Central,SI` |
| `asociados.txt` | cédula, número de asociado, nombre, código de sucursal, saldo de aportes | `118450236,1001,Juana Pereira Gomez,S01,500000.0` |
| `cuentas.txt` | tipo (A = ahorro, C = corriente), número, cédula, saldo, tasa de interés (A) o límite de sobregiro (C) | `A,A-001,303710488,200000.0,0.025` |
| `prestamos.txt` | número, cédula, monto, plazo en meses, tasa anual, fecha de solicitud, estado (ACTIVO/PAGADO/ANULADO), tipo de interés (SIMPLE/COMPUESTO) | `P-0001,206730415,1200000.0,12,0.12,2026-12-08,ACTIVO,SIMPLE` |
| `cuotas.txt` | número de préstamo, número de cuota, monto, vencimiento, estado (PENDIENTE/PAGADA/ANULADA) | `P-0001,1,112000.0,2027-01-08,PAGADA` |
| `parametros.txt` | tipo (LIMITE_SOBREGIRO, TASA_SIMPLE, TASA_COMPUESTO, TASA_AHORRO), valor, activo (SI/NO) | `TASA_SIMPLE,0.12,SI` |

Las tasas van en decimal (0.12 = 12 %) y las fechas en formato `AAAA-MM-DD`. Si un archivo no existe, el sistema lo crea vacío al arrancar. Si una línea tiene un formato incorrecto, el archivo no se carga y se muestra un error con el número de línea y el nombre del archivo.

## Declaración del uso de IA
Se usó un asistente de inteligencia artificial para:
- Generar los diagramas de `docs/`, tanto su fuente `.puml` como las imágenes `.png` y `.svg`.
- Redactar el Javadoc de las clases y los métodos.
- La corrección de la regla del préstamo único (mayúsculas) y sus dos pruebas.

