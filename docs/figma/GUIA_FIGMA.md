# Guía: wireframes y prototipo interactivo en Figma

En la carpeta `svg/` hay **18 wireframes**: las 9 pantallas en versión **Escritorio (1440 × 900)** y **Móvil (390 × 844)**.
Al importarlos, Figma los convierte en capas editables: los textos son capas de texto y los botones, rectángulos con nombre (por ejemplo, «Botón Pagar» o «Tab Pedidos»).

| # | Pantalla | Patrón que muestra |
|---|---|---|
| 01 | Catálogo (búsqueda, filtros, paginación) | Iterator |
| 02 | Pedidos (nuevo pedido, acciones, historial) | Command + State |
| 03 | Versiones del pedido | Memento |
| 04 | Pagos (cobro rechazado por Plin) | Adapter |
| 05 | Pago confirmado (Yape) | Adapter |
| 06 | Inventario y alertas | Observer |
| 07 | Reporte completo (Contador) | Proxy |
| 08 | Reporte resumido (Vendedor) | Proxy |
| 09 | Configuración (administrador) | Adapter RF2 + Strategy RF10 |

## 1. Crear el archivo e importar (5 minutos)

1. En figma.com: **New design file**. Renómbralo como `TechSolutions – Wireframes y prototipo`.
2. En el panel izquierdo, crea dos páginas: **Escritorio** y **Móvil**.
3. En la página *Escritorio*, arrastra los 9 archivos `Escritorio - … .svg` al lienzo. En *Móvil*, los 9 `Movil - … .svg`.
4. Selecciona cada wireframe importado y conviértelo en frame: clic derecho → **Frame selection** (Ctrl + Alt + G). Ponle el nombre de la pantalla, por ejemplo `01 Catálogo`.
5. Ordena los frames en fila, del 01 al 09.

## 2. Conectar el prototipo (10 minutos)

Pasa a la pestaña **Prototype** del panel derecho. Para cada conexión, selecciona la capa de origen, arrastra el círculo azul hasta el frame de destino y elige **On click → Navigate to → Smart animate** (o *Instant*).

| Desde (capa) | En la pantalla | Va a |
|---|---|---|
| Tab Catálogo / Pedidos / Pagos / Inventario / Reportes / Configuración | todas | la pantalla de esa pestaña (01, 02, 04, 06, 07, 09) |
| Botón Versiones | 02 Pedidos | 03 Versiones |
| Botón Restaurar | 03 Versiones | 02 Pedidos |
| Botón Pagar | 04 Pagos | 05 Pago confirmado |
| 🔔 (campana) | todas | 06 Inventario y alertas |
| Botón Generar reporte | 08 Reporte resumido | 07 Reporte completo *(simula ingresar como Contador)* |
| Botón Guardar | 09 Configuración | 01 Catálogo *(muestra los nuevos precios)* |
| Botón Siguiente página | 01 Catálogo | 01 Catálogo *(o un duplicado con la página 2)* |

Después marca **01 Catálogo** como *Flow starting point* (clic derecho sobre el frame → *Add starting point*) y repite lo mismo en la página *Móvil*.

Para atajar en las pestañas: conecta las 6 pestañas en un frame y copia las conexiones a los demás con **Copy/Paste prototype interactions**.

## 3. Probar y compartir

1. Pulsa **▶ Present** (arriba a la derecha) y recorre el flujo: Catálogo → Pedidos → Versiones → Pagos → Pago confirmado → Reportes.
2. Pulsa **Share** → *Anyone with the link* → **can view** → *Copy link*. Ese es el enlace que va en el informe (sección 3).
3. Para el enlace del prototipo, en modo *Present* usa **Share prototype** y copia ese enlace también.

## 4. Mapa de navegación

![Mapa de navegación](nav.png)
