# Flujo de trabajo asistido (agéntico)

Este documento describe cómo se construyó el proyecto con ayuda de un asistente de IA, qué herramientas intervinieron
y qué debe revisar y confirmar el equipo antes de entregarlo.

## 1. Objetivo

Construir y verificar un caso de uso en Java del patrón **Service Locator** para la plataforma universitaria
(avisos académicos a estudiantes), con pruebas automatizadas, UML, infografía y documentación.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Petición del equipo | Repetir el mismo procedimiento de los proyectos de Prototype y Dependency Injection, ahora para Service Locator |
| Dominio del proyecto personal | Plataforma universitaria (avisos académicos a estudiantes) |
| Entregables esperados | Código ejecutable, README, `docs/flujo_agentico.md`, UML (`.puml` + PNG/SVG), pruebas e infografía |
| Criterios de aceptación | **Propuestos por el asistente** a partir de la definición del patrón (no vinieron en un enunciado) |
| Restricciones | Código, variables y mensajes en español; carpetas organizadas; código comentado; sin dependencias externas |
| Entorno | JDK 21, sin acceso a internet (por eso no se usó Maven/JUnit) |

## 3. Pasos

| # | Paso | Resultado | Cómo se comprobó |
|---|---|---|---|
| 1 | Definir criterios de aceptación verificables para el patrón | Tabla criterio → prueba (README, sección 8) | Revisión de que cada criterio tiene al menos una prueba |
| 2 | Diseñar el caso de uso y las clases que cumplen cada rol del patrón | Tabla de roles (README, sección 2) | Revisión de diseño |
| 3 | Implementar el código | `src/main/java` | Compilación con `javac` |
| 4 | Escribir pruebas por criterio | 3 suites, 18 pruebas | Ejecución: 18 exitosas, 0 fallidas |
| 5 | **Probar las pruebas** con mutaciones temporales del código | el servicio perezoso no se guarda (se crea de nuevo en cada petición): fallan 2; pedir un servicio no registrado devuelve null en lugar de fallar: fallan 2; registrar un tipo ya registrado deja de reemplazar la implementación: fallan 2 | Ejecución de las suites sobre cada mutación; luego se descartaron |
| 6 | Revisar comentarios | Todas las clases con Javadoc y todos los métodos de varias líneas comentados | Revisión automática |
| 7 | Dibujar UML (fuente `.puml` y exportación) | `docs/uml/` | Revisión visual de los PNG |
| 8 | Elaborar la infografía con ilustraciones vectoriales | `docs/infografia_patron.png` y `.svg` | Revisión visual; se corrigieron textos desbordados y encimados |
| 9 | Redactar README y este documento con salidas reales | README con comandos y resultados | Las salidas pegadas son las generadas por los scripts |
| 10 | Verificación final desde una copia limpia | Compilar y ejecutar desde cero | Mismo resultado: 18/18 |

## 4. Agentes y herramientas utilizadas

| Agente / herramienta | Para qué se usó |
|---|---|
| Asistente de IA (Claude, de Anthropic) | Proponer el diseño y los criterios, generar código, pruebas, diagramas, infografía y documentación; ejecutar los comandos de compilación y prueba |
| JDK 21 (`javac`, `java`) | Compilar y ejecutar código, demostración y pruebas |
| Mini marco de pruebas propio (`src/test/.../marco`) | Ejecutar las pruebas sin JUnit y devolver código de salida 0/1 |
| Mermaid CLI (`mmdc`) + Chromium sin interfaz | Exportar los diagramas UML a PNG y SVG |
| Script de Python que genera SVG + Chromium sin interfaz | Generar la infografía (ilustraciones vectoriales, sin fotografías) y exportarla a PNG |
| Scripts `scripts/*.sh` y `scripts/*.bat` | Repetir compilación, pruebas y demostración en cualquier equipo |

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/universidad/localizador/**` | Código del patrón, del caso de uso y la demostración |
| `src/test/java/universidad/localizador/**` | 3 suites de pruebas, dobles de prueba (si los hay) y marco de pruebas |
| `scripts/*` | Compilar, probar y ejecutar |
| `docs/uml/*.puml` | Fuentes PlantUML (clases y secuencia) |
| `docs/uml/*.png`, `docs/uml/*.svg` | Exportaciones de los diagramas |
| `docs/uml/mermaid/*.mmd` | Versión Mermaid equivalente usada para exportar |
| `docs/infografia_patron.png`, `docs/infografia_patron.svg` | Infografía |
| `docs/resultado_pruebas.txt`, `docs/salida_demostracion.txt` | Salidas reales de pruebas y demostración |
| `README.md`, `docs/flujo_agentico.md` | Documentación |

## 6. Límites conocidos del flujo (transparencia)

- **PlantUML no estaba disponible** en el entorno. Los `.puml` se generaron como texto y **no se renderizaron**; los PNG/SVG vienen de la versión Mermaid equivalente (mismo modelo).
  Antes de entregar conviene abrir los `.puml` en PlantUML (<https://www.plantuml.com/plantuml>) para confirmar que se ven bien y, si el profesor lo exige, exportar desde ahí.
- **No se usó JUnit** porque no había acceso a internet para descargarlo. Si la materia exige JUnit, las pruebas se pueden migrar casi uno a uno.
- Los **criterios de aceptación son propuestos**, no los del profesor: contrástenlos con los de la actividad.
- El repositorio **no está subido a ningún servidor Git**: eso lo hace el equipo.
- La infografía usa **ilustraciones vectoriales dibujadas**, no fotografías. Es una **propuesta base**: si la actividad pide que la elabore el equipo, deben revisarla, ajustarla y hacerla suya (el `.svg` es editable).

## 7. Validación humana

La IA no puede validar por el equipo. Esta lista debe completarla una persona del equipo antes de entregar.

| ✔ | Verificación humana | Responsable | Fecha |
|---|---|---|---|
| ☐ | Leí el código y puedo explicar qué clase cumple cada rol del patrón (README, sección 2) | | |
| ☐ | Ejecuté `scripts/probar.sh` (o `.bat`) en mi equipo y vi `18 pruebas, 18 exitosas` | | |
| ☐ | Ejecuté la demostración y entiendo cada línea de su salida | | |
| ☐ | Confirmé que el dominio (avisos académicos a estudiantes) corresponde a mi proyecto personal | | |
| ☐ | Contrasté los criterios de aceptación propuestos con los del profesor | | |
| ☐ | Abrí los `.puml` en PlantUML y coinciden con las imágenes de `docs/uml/` | | |
| ☐ | Revisé y adapté la infografía como equipo | | |
| ☐ | Leí el README y los comandos funcionan en mi sistema operativo | | |
| ☐ | Subí el repositorio, comprobé en el navegador que se ven README, imágenes y carpetas, y copié la URL a Classroom | | |

Preguntas para defender el trabajo (el profesor puede hacerlas):

1. ¿En qué se diferencia un Service Locator de la inyección de dependencias?
2. ¿Qué son las «dependencias ocultas» y qué prueba lo muestra?
3. ¿Por qué el estado global complica las pruebas?
4. ¿Cuándo usarías un localizador y cuándo inyección?
