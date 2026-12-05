# Service Locator (localizador de servicios) en la plataforma universitaria

Caso de uso en Java del patrón **Service Locator**: enviar avisos académicos a estudiantes, donde la clase cliente pide sus servicios (repositorio y notificaciones) a un localizador central en lugar de recibirlos.

## 1. Problema y caso de uso

**Problema:** Varias clases de la plataforma necesitan los mismos servicios (consultar estudiantes, enviar avisos). Pasarlos de constructor en constructor por toda la cadena de llamadas es engorroso, y cada clase que crea sus propios servicios queda atada a una implementación concreta.

**Caso de uso (avisos académicos a estudiantes):**
- `AvisoAcademico` pide al localizador el `RepositorioEstudiantes` y el `ServicioNotificaciones` en el momento de usarlos.
- Los servicios se registran por tipo, ya creados o como perezosos (se crean al primer pedido y se reutilizan).
- Registrar de nuevo un tipo reemplaza la implementación, por ejemplo por un doble de prueba.
- Pedir un servicio no registrado lanza `ServicioNoRegistradoException`.
- `AvisoAcademicoInyectado` se incluye como contraste: la misma funcionalidad con inyección por constructor.

## 2. Patrón aplicado

| Rol | Clase en este proyecto | Responsabilidad |
|---|---|---|
| Service Locator | `LocalizadorServicios` | Registro central de servicios por tipo, con soporte de servicios perezosos |
| Acceso global | `Servicios` | Punto estático desde el que cualquier clase obtiene el localizador |
| Servicios | `RepositorioEstudiantes`, `ServicioNotificaciones` | Interfaces de lo que el cliente necesita |
| Implementaciones | `RepositorioEstudiantesMemoria`, `NotificadorConsola`, `NotificadorEspia` (prueba) | Versiones concretas intercambiables |
| Cliente | `AvisoAcademico` | Pide sus servicios al localizador al usarlos |

## 3. Decisiones de diseño clave

| Decisión | Por qué |
|---|---|
| La clave es la interfaz (`Class<T>`) | El cliente pide por tipo y recibe un objeto del tipo correcto, sin conversiones |
| Servicios perezosos con `Supplier` | No se crean servicios que nunca se usan |
| Métodos sincronizados | Registro y pedido seguros entre hilos; el servicio perezoso se crea una sola vez |
| Excepción específica cuando falta un servicio | El mensaje nombra el tipo que faltó |
| Acceso global (`Servicios`) con `reemplazar` | Cada prueba puede empezar con un localizador limpio |
| `AvisoAcademicoInyectado` como contraste | Muestra que con inyección el error aparece al crear el objeto y no más tarde |

## 4. Cuándo conviene Service Locator

**Conviene cuando:**
- Muchos servicios compartidos que no se quieren pasar de mano en mano.
- Hay que sustituir servicios en tiempo de ejecución o en pruebas.
- El código heredado no se puede pasar fácilmente a inyección de dependencias.

**Tiene costos cuando:**
- Dependencias ocultas: no aparecen en el constructor, así que no se ven al leer la clase.
- Los errores por servicios faltantes aparecen tarde, al usar el cliente.
- Es estado global: puede mezclarse entre pruebas; por eso muchos equipos prefieren la inyección de dependencias.

## 5. Estructura de carpetas

```text
├── README.md                                                # este archivo
├── docs/                                                    # documentación
│   ├── uml/                                                 # diagramas UML: fuente .puml y exportación PNG/SVG
│   │   ├── mermaid/                                         # fuente Mermaid usada para exportar
│   │   │   ├── diagrama_clases.mmd                          # diagrama de clases
│   │   │   └── diagrama_secuencia.mmd                       # diagrama de secuencia
│   │   ├── diagrama_clases.png                              # diagrama de clases
│   │   ├── diagrama_clases.puml                             # diagrama de clases
│   │   ├── diagrama_clases.svg                              # diagrama de clases
│   │   ├── diagrama_secuencia.png                           # diagrama de secuencia
│   │   ├── diagrama_secuencia.puml                          # diagrama de secuencia
│   │   └── diagrama_secuencia.svg                           # diagrama de secuencia
│   ├── flujo_agentico.md                                    # flujo de trabajo asistido
│   ├── infografia_patron.png                                # infografía del patrón
│   ├── infografia_patron.svg                                # fuente editable de la infografía
│   ├── resultado_pruebas.txt                                # salida real de las pruebas
│   └── salida_demostracion.txt                              # salida real de la demostración
├── scripts/                                                 # compilar, probar y ejecutar
│   ├── ejecutar.bat                                         # ídem (Windows)
│   ├── ejecutar.sh                                          # compila y ejecuta la demostración (Linux/macOS)
│   ├── probar.bat                                           # ídem (Windows)
│   └── probar.sh                                            # compila y ejecuta las pruebas (Linux/macOS)
├── src/                                                     # código fuente
│   ├── main/
│   │   └── java/
│   │       └── universidad/
│   │           └── localizador/                             # paquete del patrón y del caso de uso
│   │               ├── AvisoAcademico.java                  # cliente: pide sus servicios al localizador
│   │               ├── AvisoAcademicoInyectado.java         # contraste: misma función con inyección por constructor
│   │               ├── Demostracion.java                    # programa principal ejecutable
│   │               ├── Estudiante.java                      # estudiante (record)
│   │               ├── LocalizadorServicios.java            # Service Locator: registro de servicios por tipo
│   │               ├── NotificadorConsola.java              # implementación: imprime los avisos en consola
│   │               ├── RepositorioEstudiantes.java          # interfaz: consulta de estudiantes
│   │               ├── RepositorioEstudiantesMemoria.java   # implementación en memoria
│   │               ├── ServicioNoRegistradoException.java   # error: servicio no registrado
│   │               ├── ServicioNotificaciones.java          # interfaz: envío de avisos
│   │               └── Servicios.java                       # acceso global al localizador
│   └── test/
│       └── java/
│           └── universidad/
│               └── localizador/                             # paquete del patrón y del caso de uso
│                   ├── pruebas/                             # paquete del marco de pruebas
│                   │   └── marco/                           # mini marco de pruebas propio
│                   │       ├── EjecutorPruebas.java         # punto de entrada de las pruebas
│                   │       └── SuiteDePruebas.java          # mini marco de pruebas en español
│                   ├── NotificadorEspia.java                # doble de prueba: anota los avisos recibidos
│                   ├── PruebasClienteYLimitaciones.java     # pruebas del cliente y de las limitaciones del patrón
│                   ├── PruebasProveedoresPerezosos.java     # pruebas de los servicios perezosos
│                   └── PruebasRegistroYBusqueda.java        # pruebas del registro y la búsqueda por tipo
└── .gitignore                                               # archivos que Git ignora
```

## 6. Requisitos

- **JDK 17 o superior** (el código usa `record` y *pattern matching* de `instanceof`). Comprueba con `java -version` y `javac -version`.
- No se necesita Maven, Gradle ni JUnit: las pruebas usan un mini marco propio incluido en `src/test`.
- Linux/macOS: `bash`. Windows: `cmd` o PowerShell.

## 7. Cómo ejecutar

```bash
# Linux / macOS
bash scripts/ejecutar.sh

# Windows
scripts\ejecutar.bat
```

Sin scripts (desde la raíz del repositorio, en Linux/macOS):

```bash
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
java -cp out/main universidad.localizador.Demostracion
```

Salida esperada (`docs/salida_demostracion.txt`):

```text
=== Service Locator: avisos académicos ===
  (se crea el notificador por primera vez)
  [Aviso] Para a2024001@alumnos.universidad.edu.mx: Tu inscripción fue confirmada.
Aviso a 2024001 enviado: true
  [Aviso] Para a2024001@alumnos.universidad.edu.mx: Hay cambio de aula.
Aviso a 2024001 enviado: true
Aviso a 9999999 enviado: false
Error tardío por dependencia oculta: No hay ningún servicio registrado para: universidad.localizador.ServicioNotificaciones
```

## 8. Pruebas automatizadas

```bash
# Linux / macOS
bash scripts/probar.sh

# Windows
scripts\probar.bat
```

Sin scripts (desde la raíz, Linux/macOS):

```bash
mkdir -p out/main out/test
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
javac -encoding UTF-8 -cp out/main -d out/test $(find src/test/java -name "*.java")
java -cp out/main:out/test universidad.localizador.pruebas.marco.EjecutorPruebas
```

El programa termina con código 0 si todas pasan y 1 si alguna falla. Resultado real (`docs/resultado_pruebas.txt`):

```text
Suite: Cliente que usa el localizador y limitaciones del patrón
  [OK]    El cliente obtiene sus servicios del localizador y envía el aviso al correo correcto
  [OK]    Se puede cambiar la implementación sin tocar el cliente
  [OK]    Una matrícula inexistente no envía ningún aviso
  [OK]    Limitación: la dependencia faltante se descubre tarde, al usar el cliente
  [OK]    Contraste: con inyección por constructor la dependencia faltante falla al crear el objeto
  [OK]    Con las mismas dependencias, localizador e inyección producen el mismo resultado
  [OK]    El acceso global se puede sustituir y rechaza un localizador nulo

Suite: Servicios perezosos
  [OK]    Registrar un servicio perezoso no lo crea; el primer obtener sí
  [OK]    El servicio perezoso se crea una sola vez y se reutiliza
  [OK]    Registrar una instancia después anula la receta perezosa
  [OK]    Registrar una receta después reemplaza la instancia anterior
  [OK]    Con 20 hilos simultáneos el servicio perezoso se crea una sola vez

Suite: Registro y búsqueda de servicios por tipo
  [OK]    Un servicio registrado se obtiene por su tipo (misma instancia)
  [OK]    Pedir un servicio no registrado lanza ServicioNoRegistradoException con el tipo
  [OK]    Registrar de nuevo el mismo tipo reemplaza la implementación
  [OK]    Servicios de tipos distintos conviven sin mezclarse
  [OK]    estaRegistrado, eliminar y limpiar
  [OK]    Los argumentos nulos se rechazan

Resultado: 18 pruebas, 18 exitosas, 0 fallidas.
```

### Criterios de aceptación y pruebas que los cubren

> Estos criterios se propusieron a partir de la definición del patrón. Conviene contrastarlos con los que indique el profesor.

| # | Criterio de aceptación | Suite | Pruebas que lo verifican |
|---|---|---|---|
| 1 | Un servicio registrado se obtiene por su tipo | `PruebasRegistroYBusqueda` | Misma instancia; servicios de tipos distintos conviven |
| 2 | Un servicio faltante falla con un error claro | `PruebasRegistroYBusqueda` | `ServicioNoRegistradoException` con el tipo; argumentos nulos |
| 3 | La implementación se puede reemplazar, eliminar y limpiar | `PruebasRegistroYBusqueda` | Reemplazo; `estaRegistrado`, `eliminar` y `limpiar` |
| 4 | Los servicios perezosos se crean al primer pedido, una sola vez | `PruebasProveedoresPerezosos` | No se crean al registrar; una sola creación; 20 hilos |
| 5 | Registrar una instancia y registrar una receta se anulan entre sí | `PruebasProveedoresPerezosos` | La instancia anula la receta y la receta reemplaza la instancia |
| 6 | El cliente usa el localizador y se puede cambiar sin modificarlo | `PruebasClienteYLimitaciones` | Aviso al correo correcto; cambio de implementación; matrícula inexistente |
| 7 | Se documentan las limitaciones del patrón | `PruebasClienteYLimitaciones` | Falla tardía por dependencia oculta; contraste con inyección; acceso global |

**¿Las pruebas realmente detectan una violación del patrón?** Se comprobó con tres "mutaciones" temporales del código (no incluidas en el repositorio):

| Mutación | Pruebas que fallan |
|---|---|
| El servicio perezoso no se guarda (se crea de nuevo en cada petición) | 2 de 18 |
| Pedir un servicio no registrado devuelve null en lugar de fallar | 2 de 18 |
| Registrar un tipo ya registrado deja de reemplazar la implementación | 2 de 18 |

Con el código correcto pasan las 18.

## 9. UML

Fuentes PlantUML y exportaciones en [`docs/uml/`](docs/uml/).

**Diagrama de clases** (roles del patrón):

![Diagrama de clases](docs/uml/diagrama_clases.png)

**Diagrama de secuencia:**

![Diagrama de secuencia](docs/uml/diagrama_secuencia.png)

> Nota: las exportaciones PNG/SVG se generaron con Mermaid a partir de una versión equivalente de los diagramas (`docs/uml/mermaid/`).
> Para exportar desde las fuentes `.puml` con PlantUML: `plantuml -tpng docs/uml/*.puml` (o pegarlas en <https://www.plantuml.com/plantuml>).

## 10. Infografía

![Infografía de Service Locator](docs/infografia_patron.png)

Archivo: [`docs/infografia_patron.png`](docs/infografia_patron.png) (fuente editable: [`docs/infografia_patron.svg`](docs/infografia_patron.svg)).

## 11. Flujo de trabajo asistido

El proceso de construcción con asistencia de IA, las herramientas usadas y la validación humana están en [`docs/flujo_agentico.md`](docs/flujo_agentico.md).
