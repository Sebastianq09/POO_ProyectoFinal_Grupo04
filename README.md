# Sistema de Gestión de Producción – Empresa Textil Gamarra

Proyecto final del curso **Programación Orientada a Objetos (2026-2)**.
Aplicación de escritorio en **Java + Swing (JFrame)** que gestiona prendas, materia prima, clientes, pedidos de producción, facturación y reportes de una empresa de confecciones de Gamarra.

Todos los datos se guardan **en memoria, en arreglos de objetos**. No se usa base de datos, archivos ni librerías externas: solo el JDK.

---

## 1. Cómo ejecutar

**Requisito:** JDK 8 o superior. El código es compatible con Java 8 y se probó con JDK 21.

### Opción A – JAR listo
```
java -jar SistemaTextil.jar
```
(o doble clic en `SistemaTextil.jar`)

### Opción B – Scripts
- Windows: doble clic en `compilar_y_ejecutar.bat`
- Linux/Mac: `./compilar_y_ejecutar.sh`

### Opción C – NetBeans
1. *File → New Project → Java with Ant → Java Project with Existing Sources*.
2. En *Source Package Folders*, agrega la carpeta `src`.
3. Clase principal: `textil.Main`. Ejecuta con F6.

### Opción D – IntelliJ IDEA
*File → Open* y elige la carpeta del proyecto. Marca `src` como *Sources Root* (clic derecho → *Mark Directory as*) y ejecuta `textil.Main`.

> Si los acentos se ven mal, configura la codificación del proyecto en **UTF-8**.

## 2. Usuarios de prueba

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Ejecutivo de Ventas | `ventas` | `ventas123` |
| Ejecutivo de Ventas | `lparedes` | `ventas456` |
| Jefe de Producción | `produccion` | `prod123` |
| Jefe de Producción | `mflores` | `prod456` |

Al iniciar, el sistema ya trae cargados (clase `DatosPrueba`): 8 telas, 7 insumos, 6 modelos (uno descontinuado), 3 servicios, 2 paquetes, 5 clientes y **8 pedidos en estados distintos** (Registrado, Confirmado, En Confección, En Control de Calidad con defectuosas, Listo para Despacho, Entregado a tiempo, Entregado con retraso y Cancelado). Así se pueden probar todas las funciones sin cargar nada a mano.

## 3. Estructura del proyecto

```
src/textil/
├── Main.java                  Punto de entrada
├── interfaces/                Validable, Calculable, Costeable, Descontable, Autenticable, Gestionable<T>
├── modelo/                    Clases del dominio (entidades)
│   ├── Persona (abstracta) → Empleado (abstracta) → Administrador, EjecutivoVentas, JefeProduccion
│   ├── Persona → Cliente (abstracta) → ClienteMinorista, ClienteMayorista, ClienteInstitucional
│   ├── ModeloPrenda (abstracta) → Polo, Jean, Casaca
│   ├── Comprobante (abstracta) → Boleta, Factura
│   ├── Tela, Insumo, ServicioAcabado, PaquetePromocional
│   ├── Pedido, DetallePedido, DetalleServicio, DetallePaquete, CambioEstado
│   └── Talla, EstadoPedido (enum), Opcion
├── gestor/                    Lógica de negocio con ARREGLOS DE OBJETOS
│   ├── Sistema (Singleton que agrupa a todos los gestores)
│   ├── GestorEmpleados, GestorClientes, GestorModelos      (implementan Gestionable<T>)
│   ├── GestorInventario, GestorServicios, GestorPedidos, GestorComprobantes, GestorReportes
│   ├── RequerimientoMateriales, TablaReporte
│   └── DatosPrueba
├── vista/                     Interfaz gráfica (JFrame / JDialog)
│   └── VentanaBase (abstracta) → LoginFrame, MenuPrincipalFrame, EmpleadosFrame, ModelosFrame, ...
└── util/                      Fechas, Validador
docs/                          Diagramas de clases UML (Mermaid + PNG)
```

## 4. Dónde se aplica cada concepto de POO

| Concepto | Dónde |
|---|---|
| **Clases y objetos** | Todo el paquete `modelo`. |
| **Arreglos de objetos** | `Empleado[]`, `Cliente[]`, `ModeloPrenda[]`, `Tela[]`, `Insumo[]`, `Pedido[]`, `Comprobante[]` en los gestores; `DetallePedido[]`, `CambioEstado[]` dentro de `Pedido`; `ModeloPrenda[]` dentro de `PaquetePromocional`. Cada arreglo lleva su contador y crece con `Arrays.copyOf`. |
| **Herencia** | `Persona → Empleado → Administrador/EjecutivoVentas/JefeProduccion`, `Persona → Cliente → 3 tipos`, `ModeloPrenda → Polo/Jean/Casaca`, `Comprobante → Boleta/Factura`, `VentanaBase → todas las ventanas`. |
| **Clases abstractas** | `Persona`, `Empleado`, `Cliente`, `ModeloPrenda`, `Comprobante`, `VentanaBase`. |
| **Polimorfismo** | `calcularCostoProduccion(Talla)`: Polo = tela + costura; Jean = + lavado; Casaca = + forro + avíos (RF02). `calcularDescuento(Pedido)` según el tipo de cliente (RF03). `getOpciones()` arma el menú de cada rol (RF09). `validar()` sobrescrito en `Factura` (exige RUC) y `Boleta` (RF07). |
| **Interfaces** | `Validable`, `Calculable` (Pedido y Comprobante con IGV), `Costeable` (prendas y paquetes), `Descontable` (clientes), `Autenticable` (empleados), `Gestionable<T>` (CRUD de los gestores). |
| **Encapsulamiento** | Atributos `private`/`protected` con getters y setters. |
| **Enumeraciones** | `Talla`, `EstadoPedido`. |
| **Singleton** | `Sistema.getInstancia()`. |

## 5. Requerimientos y dónde se cumplen

| RF | Implementación |
|---|---|
| RF01 Personal | `GestorEmpleados` + `EmpleadosFrame`. No permite DNI ni usuario repetidos. |
| RF02 Modelos | `ModeloPrenda` y subclases + `ModelosFrame`. Un modelo descontinuado no aparece en Nuevo Pedido y es rechazado por `validarPedido`. |
| RF03 Clientes | `Cliente` y subclases + `ClientesFrame`. Mayorista: 10% desde 200 prendas. Institucional: 15% si el pedido incluye un servicio de logo. |
| RF04 Materia prima | `GestorInventario`, `GestorServicios`, `MateriaPrimaFrame`, `ServiciosPaquetesFrame`. |
| RF05 Pedidos | `GestorPedidos.validarPedido()`: (a) tela con 5% de merma, descontando la tela ya reservada por otros pedidos; (b) insumos; (c) capacidad de la planta (prendas/día × días hábiles − pedidos comprometidos); (d) mínimo 50 prendas y entrega de al menos 7 días. Cada rechazo muestra la causa exacta. |
| RF06 Estados | Registrado → Confirmado (adelanto 50%) → En Corte (descuenta tela e insumos) → En Confección → En Acabado (solo si hay estampado o bordado) → Control de Calidad (defectuosas por talla y reconfección) → Listo para Despacho → Entregado. Cancelación: antes del corte se devuelve el adelanto; después queda retenido. Cada cambio queda en el historial y un pedido Entregado o Cancelado ya no se puede modificar. |
| RF07 Facturación | `Comprobante`, `Boleta`, `Factura`, `FacturacionDialog`. Correlativo por serie (B001 / F001), detalle, subtotal, IGV 18%, total, adelanto y saldo. |
| RF08 Reportes | `GestorReportes` + `ReportesFrame`: producción, consumo y merma, stock mínimo, productividad, ingresos y margen. |
| RF09 Seguridad | `LoginFrame` (3 intentos) + menú por rol con `getOpciones()`. |
| RF10 Usabilidad | Formularios validados, mensajes claros, `TableroFrame` (pedidos por etapa, atrasados en rojo) y `StockTelasFrame` (stock por tipo y color, accesible desde Nuevo Pedido). |

**Supuestos de diseño** (mencionarlos en el informe):
- Los precios se registran sin IGV; el IGV (18%) se suma en el comprobante.
- Los servicios de acabado se aplican a todas las prendas sueltas del pedido. Los paquetes ya traen sus servicios incluidos en el precio promocional.
- El descuento por tipo de cliente se aplica solo a las prendas sueltas, no a los paquetes, porque estos tienen precio cerrado.
- Las prendas defectuosas se reconfeccionan con la tela de merma (el 5% reservado en el corte).
- La planta confecciona 400 prendas por día hábil (lunes a viernes).

## 6. Pruebas sugeridas para el informe (sección 3.2)

1. **Login denegado:** usuario `admin` con contraseña `123`.
2. **Menú por rol:** entrar como `admin`, `ventas` y `produccion` y comparar los menús.
3. **Pedido rechazado por tela:** como `ventas`, crear un pedido de 400 *Polo Clásico Pima* color *azul marino* talla M → «Faltan 32.7 m de Jersey Algodón Pima color azul marino…».
4. **Pedido rechazado por fecha:** entrega a 3 días → «La fecha de entrega debe ser de al menos 7 días…».
5. **Pedido rechazado por mínimo:** 20 prendas → «El pedido debe tener como mínimo 50 prendas…».
6. **Pedido válido:** 60 casacas negras + bordado para *Corporación Minera* → se registra en estado «Registrado» con el descuento institucional.
7. **Flujo completo:** registrar el adelanto (Ventas) → corte, confección, acabado y calidad con 3 defectuosas, reconfección y aprobación (Producción) → despachar con Factura (Ventas).
8. **Factura sin RUC:** intentar una factura para *Rosa Quispe* (DNI) → el sistema exige RUC.
9. **Cancelación:** cancelar PED-00003 (Confirmado) → adelanto devuelto.
10. **Reportes y tablero:** abrirlos como `admin`.

## 7. Integrantes – Grupo 04 (Universidad de Lima, Sección 453)

Docente: José Miguel Flores Ingaruca

| Integrante | Código | Requerimientos | Funcionalidades |
|---|---|---|---|
| **Sebastian Alejandro Quispe Colque** (líder) | 20242838 | RF01, RF02, RF09, RF10 | Login y menú por rol, gestión de personal, modelos de prendas (costo polimórfico), tablero y stock de telas |
| **César Sebastian Porras Urbina** | 20223890 | RF03, RF05, RF07 | Clientes y descuentos, registro y validación de pedidos, facturación (boleta/factura) |
| **Williams Isaac Oroya Torres** | 20201523 | RF04, RF06, RF08 | Telas, insumos, servicios y paquetes; flujo de estados del pedido; reportes gerenciales |

Cada archivo `.java` indica a su autor con la etiqueta `@author`.
