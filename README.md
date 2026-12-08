# TechSolutions · Plataforma de Gestión Empresarial

Aplicación web para pymes peruanas que integra **ventas, inventario, pagos en línea y reportes financieros**.
Proyecto de la evaluación final del curso **Patrones de Diseño de Software** (IDAT).

| Problema del caso | Patrón aplicado | Requisitos |
|---|---|---|
| Pasarelas de pago incompatibles (PayPal, Yape, Plin) | **Adapter** | RF1, RF2 |
| Reportes financieros sin control de acceso | **Proxy** (protección + carga perezosa + caché) | RF3, RF4 |
| No hay alertas de stock bajo | **Observer** | RF5, RF6 |
| Acciones de pedidos sin registro ni reversión | **Command** + **Memento** | RF7, RF8 |
| El pedido debe comportarse distinto según su estado | **State** | apoyo a RF7/RF8 |
| Políticas de precios flexibles | **Strategy** | RF9, RF10 |
| Catálogos grandes y lentos de recorrer | **Iterator** | RF11, RF12 |
| Eventos de pedidos dispersos en la interfaz | **GRASP Controlador** (`ControladorPedidos`) | RF7, RF8 |

### Patrón GRASP aplicado: Controlador

Además de los patrones GoF, el proyecto aplica **un patrón GRASP: Controlador**, en la clase [`aplicacion/ControladorPedidos.java`](src/main/java/com/techsolutions/plataforma/aplicacion/ControladorPedidos.java).

| Pregunta | Respuesta |
|---|---|
| ¿Dónde, en la página? | Sección **Pedidos** del dashboard y sus modales: Nuevo pedido, Aplicar descuento, Confirmar cancelación y Versiones, además de los botones Procesar, Deshacer, Encolar y Ejecutar cola. |
| ¿Cómo funciona? | La página llama a la API; `PedidoController` solo traduce HTTP y delega en `ControladorPedidos`, que crea el comando y lo entrega a `GestorComandos` para ejecutarlo y registrarlo en el historial. |
| ¿Para qué sirve? | Todas las acciones sobre pedidos siguen un mismo camino: quedan registradas, se pueden deshacer y la interfaz no contiene reglas de negocio. |
| ¿Por qué se eligió? | La gestión de pedidos recibe muchos eventos desde varios canales y el caso exige historial y reversión (RF7, RF8). |

Diagrama de secuencia: [`docs/uml/png/10-Secuencia-Controlador.png`](docs/uml/png/10-Secuencia-Controlador.png). El detalle está en la sección 7 del informe; los demás principios GRASP presentes en el diseño se describen como referencia en su Anexo B.

### Enlaces

- **Repositorio:** https://github.com/rv7071597-dot/techsolutions-plataforma
- **Diseño en Figma:** https://www.figma.com/design/sL32Iv8s6iBCy7RwKYWVdC/TechSolutions---Wireframes-y-prototipo
- **Prototipo interactivo:** https://www.figma.com/proto/sL32Iv8s6iBCy7RwKYWVdC/TechSolutions---Wireframes-y-prototipo?page-id=0%3A1&starting-point-node-id=21%3A2
- **Informe técnico:** [`docs/informe/Sustentacion_Tecnica_TechSolutions.pdf`](docs/informe/Sustentacion_Tecnica_TechSolutions.pdf)

---

## 1. Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 o superior (probado con 17 y 21) |
| Maven | 3.9 o superior *(opcional: VS Code e IntelliJ traen Maven integrado)* |
| Navegador | Chrome, Edge o Firefox actualizados |
| IDE sugerido | Visual Studio Code con *Extension Pack for Java* y *Spring Boot Extension Pack*, o IntelliJ IDEA |

## 2. Instalación

```bash
git clone https://github.com/rv7071597-dot/techsolutions-plataforma.git
cd techsolutions-plataforma
mvn clean install        # descarga dependencias, compila y ejecuta las pruebas
```

## 3. Ejecución

**Opción A – Maven**

```bash
mvn spring-boot:run
```

**Opción B – VS Code / IntelliJ**: abrir `src/main/java/com/techsolutions/plataforma/TechSolutionsApplication.java` y pulsar **Run**.

Luego abrir **http://localhost:8080**. Al iniciar se cargan datos de ejemplo: 14 productos y 4 pedidos (2 pagados con Yape y PayPal, 1 procesado y 1 pendiente con descuento). El procesamiento del pedido de smartphones deja el producto **SMP-300** bajo su mínimo, por lo que Gerente y Compras ya tienen una alerta.

La interfaz es un panel de control con menú lateral (Resumen, Catálogo, Pedidos, Pagos, Inventario, Reportes y Configuración), modo oscuro y notificaciones. Los pedidos se crean, editan (descuento), cobran y restauran desde **ventanas modales**; el menú muestra solo las opciones que permite el rol del usuario.

### Usuarios de demostración

| Usuario | Clave | Rol | Qué puede hacer |
|---|---|---|---|
| `gerente` | `gerente123` | Gerente | Reporte completo, alertas de stock, reponer y configurar mínimos |
| `contador` | `contador123` | Contador | Reporte completo |
| `compras` | `compras123` | Compras | Reporte resumido, alertas de stock, reponer y configurar mínimos |
| `vendedor` | `vendedor123` | Vendedor | Pedidos y pagos, reporte resumido |
| `admin` | `admin123` | Administrador | Habilitar pasarelas y cambiar la estrategia de precios (sin acceso a reportes) |

### Datos para probar los pagos

| Pasarela | Cuenta válida | Regla del proveedor (simulada) |
|---|---|---|
| PayPal | cualquier correo, p. ej. `cliente@correo.pe` | Cobra en dólares (tasa 0.27) |
| Yape | celular de 9 dígitos que empiece con 9, p. ej. `987654321` | Cobra en céntimos |
| Plin | celular de 9 dígitos que empiece con 9 | Límite de S/ 500 por operación |

## 4. Pruebas

```bash
mvn test
```

En VS Code también se pueden ejecutar desde el panel **Testing** (ícono del matraz). Son **37 pruebas unitarias** con JUnit 5, una clase por patrón:

| Clase de prueba | Patrón | Pruebas |
|---|---|---|
| `AdapterTest` | Adapter | 6 |
| `ProxyTest` | Proxy | 5 |
| `ObserverTest` | Observer | 5 |
| `CommandMementoTest` | Command + Memento | 7 |
| `StateTest` | State | 4 |
| `StrategyTest` | Strategy | 5 |
| `IteratorTest` | Iterator | 5 |

Resultado esperado: `Tests run: 37, Failures: 0, Errors: 0, Skipped: 0`.

## 5. Estructura del repositorio

```
├── README.md
├── pom.xml
├── docs/
│   ├── uml/            → TechSolutions.mdj (StarUML) e imágenes PNG de cada diagrama
│   ├── figma/          → diseño de las 31 pantallas en SVG (escritorio y móvil), mapa de navegación y guía del prototipo
│   └── informe/        → documento de sustentación técnica (Word y PDF)
└── src/
    ├── main/java/com/techsolutions/plataforma/
    │   ├── TechSolutionsApplication.java
    │   ├── aplicacion/      GRASP Controlador: ControladorPedidos
    │   ├── catalogo/        ITERATOR: Iterador, CatalogoProductos, IteradorCatalogo, IteradorPaginado
    │   ├── config/          Ensamblado de Spring y datos de demostración
    │   ├── inventario/      OBSERVER: Inventario (sujeto), ObservadorStock, NotificadorPorRol, AuditoriaStock
    │   ├── modelo/          Producto, Usuario, Rol, Notificacion…
    │   ├── pago/            ADAPTER: PasarelaPago, PayPalAdapter, YapeAdapter, PlinAdapter, GestorPasarelas
    │   │   └── externo/     APIs externas simuladas (adaptees): PayPalSdk, YapeApi, PlinClient
    │   ├── pedido/          Pedido, MEMENTO: PedidoMemento y HistorialVersiones
    │   │   ├── comando/     COMMAND: ComandoPedido, comandos concretos, GestorComandos (invocador)
    │   │   └── estado/      STATE: EstadoPedido y sus estados
    │   ├── precio/          STRATEGY: EstrategiaPrecio, PrecioEstandar, PrecioDescuentoPorcentual, PrecioDinamico
    │   ├── reporte/         PROXY: ServicioReportes, ServicioReportesReal, ProxyServicioReportes
    │   ├── repositorio/     Repositorios en memoria
    │   ├── seguridad/       Autenticación y roles
    │   └── web/             Controladores REST (sin lógica de negocio)
    ├── main/resources/static/index.html   Interfaz web tipo dashboard con modales (responsive)
    └── test/java/…          Pruebas unitarias por patrón
```

Las clases de los patrones **no dependen de Spring**: Spring solo las ensambla en `config/PlataformaConfig.java`. Por eso las pruebas corren rápido y sin levantar el servidor.

## 6. API REST

Los recursos protegidos reciben las credenciales en las cabeceras `X-Usuario` y `X-Clave`.

| Método | Ruta | Descripción | Patrón |
|---|---|---|---|
| GET | `/api/catalogo?pagina=1&tamanio=6&texto=&categoria=&precioMaximo=&soloConStock=` | Catálogo paginado y filtrado | Iterator |
| GET | `/api/pedidos` · `/api/pedidos/{id}` | Listar / consultar pedidos | – |
| POST | `/api/pedidos` | Crear pedido `{cliente, items:[{codigo,cantidad}]}` | Command |
| POST | `/api/pedidos/{id}/procesar` · `/descuento` · `/cancelar` | Acciones del pedido | Command + State |
| GET | `/api/pedidos/{id}/versiones` | Versiones guardadas | Memento |
| POST | `/api/pedidos/{id}/restaurar` | Volver a una versión `{version}` | Memento |
| POST | `/api/comandos/deshacer` | Deshacer la última acción | Command + Memento |
| POST | `/api/comandos/encolar` · `/api/comandos/ejecutar-cola` | Encolar y ejecutar comandos | Command |
| GET | `/api/comandos/historial` | Historial de comandos | Command |
| POST | `/api/pagos` | Pagar `{pedidoId, pasarela, cuenta}` | Adapter |
| GET / PUT | `/api/pasarelas` · `/api/pasarelas/{codigo}` | Ver / habilitar pasarelas (admin) | Adapter |
| GET | `/api/reportes?periodo=AAAA-MM` | Reporte financiero (completo o resumen según rol) | Proxy |
| GET | `/api/inventario` · `/api/notificaciones` | Stock y alertas del rol | Observer |
| PUT | `/api/inventario/{codigo}/stock-minimo` | Configurar mínimo `{stockMinimo}` | Observer |
| POST | `/api/inventario/{codigo}/reponer` | Reponer stock `{cantidad}` | Observer |
| GET / PUT | `/api/precios` · `/api/precios/estrategia` | Ver / cambiar estrategia `{codigo, porcentaje}` | Strategy |

Ejemplo con PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/api/reportes?periodo=2026-11 -Headers @{ "X-Usuario"="contador"; "X-Clave"="contador123" }
```

## 7. Control de versiones sugerido

Para que el historial refleje la evolución del proyecto, se recomienda subirlo en commits por etapa, por ejemplo:

1. `chore: estructura inicial Spring Boot y README`
2. `feat(modelo): productos, usuarios, roles y repositorios`
3. `feat(adapter): pasarelas PayPal, Yape y Plin con interfaz común`
4. `feat(proxy): control de acceso, carga perezosa y caché de reportes`
5. `feat(observer): alertas de stock bajo para Gerente y Compras`
6. `feat(state): estados del pedido`
7. `feat(command-memento): comandos de pedido, historial, deshacer y versiones`
8. `feat(strategy): estrategias de precio configurables`
9. `feat(iterator): catálogo paginado con filtros`
10. `feat(web): API REST e interfaz web responsive`
11. `test: pruebas unitarias por patrón`
12. `docs: diagramas UML, diseño de Figma e informe`

## 8. Integrantes

| Integrante |
|---|
| López López, Juan Diego |
| Porras León, Araceli Yobana |
| Torres Tito, Irvin Eduardo |
| Merino García, Grisel Dayana |
| Pichilingue Valverde, Rodrigo Enrique |
