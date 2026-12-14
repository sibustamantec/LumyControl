# LumyControl - Proyecto de Gestión Veterinaria

**Universidad Nacional de Colombia - Programación Orientada a Objetos**

LumyControl es una aplicación de consola escrita en **Java** (interfaz gráfica con **Swing**) que ofrece a las veterinarias una herramienta digital para llevar el control de los aspectos principales del negocio: pacientes, historias clínicas, consultas, facturación, inventario y cierre diario.

Al ejecutarse abre **dos interfaces en paralelo**: una **ventana gráfica (Swing)** y un **menú interactivo por consola**, que operan sobre los mismos datos. La información se **guarda y recupera automáticamente** en archivos de texto.

## Tabla de contenidos

- [Equipo](#equipo)
- [Funcionalidades](#funcionalidades)
- [Reglas de negocio](#reglas-de-negocio)
- [Persistencia de datos](#persistencia-de-datos)
- [Tecnologías](#tecnologías)
- [Requisitos previos](#requisitos-previos)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Guía de uso](#guía-de-uso)

## Equipo

| Nombre | Rol | GitHub |
|---|---|---|
| Sindy Tatiana Bustamante Cardenas | Desarrolladora | sibustamantec |
| Joel Emmanuel García Góngora | Desarrollador | JGarcia734 |
| Andrey Santiago García Perilla | Desarrollador | AndGarcia-Unal | 
| Manuel Felipe Reyes Gutiérrez | Desarrollador | mareyesgu |

## Funcionalidades

- **Pacientes:** registro de tutores (propietarios) y de sus mascotas, con datos como especie, raza, sexo, color, peso, microchip, alimentación y alergias.
- **Consultas:** registro de anamnesis, examen clínico por sistemas, diagnóstico y tratamiento.
- **Historia clínica:** consulta en versión resumida o completa para cada paciente.
- **Alertas clínicas:** aviso automático de fiebre o constantes vitales fuera de rango, y de vacunación o desparasitación pendientes.
- **Recibos:** generación de recibos con servicios y productos, y registro del pago.
- **Programa de fidelidad:** los tutores acumulan puntos con cada pago y obtienen descuentos.
- **Inventario:** control de productos de venta e insumos de la clínica, con registro, con reabastecimiento, alerta de stock bajo y **buscador** por nombre o código (sin importar mayúsculas ni tildes).
- **Gasto de insumos:** registro de los insumos consumidos en la clínica, que se descuentan del inventario.
- **Catálogo de servicios (polimórfico):** servicios con costo base, de tres tipos: consulta especializada, procedimiento quirúrgico y servicio preventivo.
- **Matriz de Jaulas:** cuadrícula de 2 filas × 5 columnas con el estado de cada jaula (libre, ocupada, sin adecuar). Permite consultar, hospitalizar pacientes, dar de alta y adecuar jaulas.
- **Cierre del día:** resumen de consultas, pacientes atendidos, ventas, utilidad, ingresos, insumos gastados y productos con stock bajo.
- **Persistencia automática:** toda la información se guarda en archivos de texto y se recupera al iniciar la aplicación.
- **Manejo de errores:** excepciones propias (`ClinicaException` y sus subclases) para datos inválidos, registros duplicados, stock insuficiente, jaulas no disponibles, recibos ya pagados y falta de consentimiento.

## Reglas de negocio

| Regla | Detalle |
|---|---|
| Fiebre | Temperatura mayor a 39.2 °C |
| Constantes vitales (canino) | FC: 60-150 lpm · FR: 10-35 rpm |
| Constantes vitales (felino) | FC: 100-240 lpm · FR: 12-40 rpm |
| Vacunación | Se requiere si no hay registro o pasó más de 1 año |
| Desparasitación | Se requiere si no hay registro o pasaron más de 3 meses |
| Recargo nocturno | 20 % sobre los servicios en consultas entre las 20:00 y las 06:00 |
| Recargo Urgencia | 30 % para procedimientos quirúrgicos de emergencia |
| Hospitalización quirúrgica | El costo de un procedimiento quirúrgico aumenta según las horas de cuidados: $25.000 por hora (valor fijado por el equipo en el código) |
| Consentimiento | Los procedimientos quirúrgicos siempre lo requieren; las consultas especializadas, solo si son intrusivas; los preventivos, nunca |
| Puntos de fidelidad | 1 punto por cada $2.000 del costo base, al pagar el recibo |
| Descuento por fidelidad | 5 % (50-99 puntos), 10 % (100-199), 15 % (200 o más) |
| Stock bajo | Cuando la cantidad es menor o igual al stock mínimo |

## Persistencia de datos

La información no se pierde al cerrar la aplicación: el paquete `persistencia` (`GestorPersistencia`) la guarda en archivos de texto y la recupera al iniciar.

- **Dónde:** una carpeta `datos/` que se crea en el directorio desde el que se ejecuta la aplicación, con un archivo por entidad (`tutores.txt`, `mascotas.txt`, `productos.txt`, `servicios.txt`, `consultas.txt`, `recibos.txt`, `jaulas.txt`, entre otros).
- **Formato:** cada línea es un registro y sus campos van separados por `;`. Los caracteres especiales (`;`, `,`, saltos de línea) se escapan para no romper el formato.
- **Cuándo se guarda:** al cerrar la ventana y después de cada operación realizada desde la consola.
- **Cuándo se carga:** al iniciar `app.Main`. Si la carga falla, la aplicación se detiene en lugar de continuar con datos incompletos, para no sobrescribir los archivos existentes.
- **Errores:** los problemas de lectura o escritura se informan mediante `PersistenciaException` (subclase de `ClinicaException`).

## Tecnologías

- **Lenguaje:** Java 21
- **Paradigma:** Programación Orientada a Objetos
- **Interfaz:** Swing (`JFrame`, `CardLayout`)
- **IDE utilizado:** IntelliJ IDEA

## Requisitos previos

- Git
- JDK 21 o superior

## Instalación y ejecución

El proyecto está organizado en paquetes, por lo que hay que compilar todos los archivos juntos y ejecutar la clase `app.Main`. Los comandos están pensados para **PowerShell** (Windows).

```powershell
# 1. Clonar el repositorio
git clone https://github.com/sibustamantec/LumyControl.git
cd LumyControl/src

# 2. Compilar
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java).FullName

# 3. Ejecutar
java -cp out app.Main
```

## Estructura del proyecto

```
LumyControl/
├── src/
│   ├── app/
│   │   └── Main.java                       # Punto de entrada: abre la ventana principal
│   ├── modelo/                             # Clases del dominio
│   │   ├── Tutor.java                      # Propietario de las mascotas y puntos de fidelidad
│   │   ├── Mascota.java                    # Paciente
│   │   ├── HistoriaClinica.java            # Historial de consultas de una mascota
│   │   ├── ConsultaGeneral.java            # Consulta médica
│   │   ├── Anamnesis.java                  # Datos reportados por el tutor
│   │   ├── ExamenClinico.java              # Constantes vitales y examen por sistemas
│   │   ├── Servicio.java                   # Clase abstracta: servicio del catálogo
│   │   ├── ConsultaEspecializada.java      # Subclase: especialidad y procedimientos especiales
│   │   ├── ProcedimientoQuirurgico.java    # Subclase: riesgo, urgencia, hospitalización
│   │   ├── ServicioPreventivo.java         # Subclase: vacunación o desparasitación y próxima aplicación
│   │   ├── Facturable.java                 # Interfaz: lo que puede aparecer en un recibo
│   │   ├── Producto.java                   # Producto de venta o insumo
│   │   ├── LineaProducto.java              # Producto y cantidad dentro de un recibo
│   │   ├── Jaula.java                      # Posición, estado y paciente
│   │   └── Recibo.java                     # Facturación, recargos, descuentos y pago
│   ├── servicio/
│   │   └── Clinica.java                    # Lógica del negocio: registros, búsquedas, jaulas y cierre
│   ├── persistencia/
│   │   └── GestorPersistencia.java         # Guardado y carga de los datos en archivos de texto
│   ├── excepciones/                        # Excepciones propias (base: ClinicaException)
│   │   ├── ClinicaException.java
│   │   ├── ConsentimientoRequeridoException.java
│   │   ├── DatoInvalidoException.java
│   │   ├── JaulaNoDisponibleException.java
│   │   ├── PersistenciaException.java
│   │   ├── ReciboPagadoException.java
│   │   ├── RegistroDuplicadoException.java
│   │   └── StockInsuficienteException.java
│   └── interfaz/                           # Capa visual (Swing)
│       ├── VentanaPrincipal.java           # Ventana con menú lateral y pantalla activa
│       ├── PanelMenu.java                  # Menú lateral de navegación
│       ├── Estilo.java                     # Colores y estilos compartidos
│       ├── PanelInicio.java                # Inicio: resumen, alertas y accesos rápidos
│       ├── PanelRegistrarPaciente.java     # Registro de tutor y mascota
│       ├── PanelNuevaConsulta.java         # Nueva consulta y recibo
│       ├── PanelHistoriaClinica.java       # Historia clínica
│       ├── PanelTutores.java               # Consulta de tutores y sus mascotas
│       ├── PanelJaulas.java                # Matriz de jaulas
│       ├── PanelRecibos.java               # Recibos
│       ├── PanelInventario.java            # Inventario y buscador
│       ├── PanelCatalogoServicios.java     # Catálogo de servicios
│       ├── PanelGastoInsumos.java          # Gasto de insumos
│       └── PanelCierreDia.java             # Cierre del día
├── .gitignore
└── README.md
```

## Guía de uso

Al ejecutar `app.Main` se abre la ventana principal con el menú lateral.

**Flujo recomendado la primera vez:**

1. **Catálogo de servicios:** registrar al menos un servicio (ej. "Cirugía").
2. **Inventario:** registrar productos de venta o insumos.
3. **Registrar Paciente:** registrar un tutor y su mascota.
4. **Nueva Consulta:** se pide anamnesis, examen clínico, diagnóstico y tratamiento; luego se agregan servicios y productos, y se genera el recibo.
5. **Recibos:** consultar o pagar los recibos pendientes.
6. **Cierre del día:** ver el resumen de la jornada.

**Notas:**
- Las mascotas se buscan por **microchip o nombre**.
- Los tutores se identifican por su **documento de identidad**.
- Los productos se buscan por **nombre o código**.
- Las fechas se ingresan en formato `aaaa-mm-dd`, y fecha y hora en `aaaa-mm-dd HH:mm`.
