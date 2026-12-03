# Guía: diseño y prototipo interactivo en Figma

**Diseño:** https://www.figma.com/design/sL32Iv8s6iBCy7RwKYWVdC/TechSolutions---Wireframes-y-prototipo
**Prototipo:** https://www.figma.com/proto/sL32Iv8s6iBCy7RwKYWVdC/TechSolutions---Wireframes-y-prototipo?page-id=0%3A1&starting-point-node-id=21%3A2

El archivo de Figma reproduce exactamente la interfaz implementada (`src/main/resources/static/index.html`): panel de control con menú lateral, indicadores y ventanas modales para los pedidos. En la carpeta `wireframes/` están las mismas pantallas en SVG editable (textos, rectángulos e íconos), listas para importar.

## Pantallas

| Escritorio (1440 px, 18 pantallas) | Móvil (390 px, 13 pantallas) | Patrón que muestra |
|---|---|---|
| 01 Inicio de sesión | 01 Inicio de sesión | Proxy (credenciales y rol) |
| 02 Resumen | 02 Resumen · 03 Menú lateral | Observer (alertas), State (pedidos por estado) |
| 03 Catálogo | 04 Catálogo | Iterator |
| 04 Pedidos · 08 Nuevo pedido · 09 Aplicar descuento · 13 Confirmar cancelación | 05 Pedidos · 06 Nuevo pedido | Command + State |
| 10 Versiones del pedido | – | Memento |
| 05 Pagos · 11 Cobrar pedido · 12 Pago rechazado por Plin · 14 Pago confirmado | 07 Cobrar pedido | Adapter |
| 06 Inventario y alertas · 18 Inventario y alertas (Compras) | 08 Inventario y alertas · 13 Inventario y alertas (Compras) | Observer |
| 07 Reporte completo (Gerente) · 15 Reporte resumido (Vendedor) · 17 Reporte completo (Contador) | 09 Reporte completo · 11 Reporte resumido (Vendedor) · 12 Reporte completo (Contador) | Proxy |
| 16 Configuración (Administrador) | 10 Configuración | Adapter RF2 + Strategy RF10 |

## Prototipo

- Cada página (**Escritorio** y **Móvil**) tiene su flujo de inicio en «01 Inicio de sesión».
- Conexiones (151 en total): menú lateral, botones de cada pedido (Descuento, Versiones, Cobrar, Cancelar), botones de los modales (Crear, Aplicar, Cobrar, Restaurar, Cerrar), campana de alertas, salir y usuarios de prueba.
- En el inicio de sesión, los cinco usuarios de prueba llevan a la vista principal de su rol: **gerente** → Resumen, **contador** → Reporte completo, **compras** → Inventario y alertas, **vendedor** → Reporte resumido, **admin** → Configuración.
- En «11 Cobrar pedido», cambiar la pasarela a Plin muestra el rechazo por el límite de S/ 500; **Cobrar** con Yape lleva a «14 Pago confirmado».

Para recorrerlo: abrir el enlace del prototipo y hacer clic en **Ingresar**.

## Mapa de navegación

![Mapa de navegación](nav.png)
