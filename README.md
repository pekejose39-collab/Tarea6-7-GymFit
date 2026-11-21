# GymFit Manager · Rediseño de la pantalla «Alta de socio»

Práctica de Desarrollo de Interfaces · Temas 6 y 7 · RA 4.

Prototipo funcional en **JavaFX 21 + FXML** (editable con Scene Builder) de la pantalla de alta de socios de GymFit, rediseñada a partir de una evaluación heurística.

## Estructura

```
src/main/java/es/gymfit/
  App.java                  → arranque (ventana 1280 × 800)
  AltaSocioController.java  → validación, confirmaciones, tabla, filtros
  Socio.java                → modelo
src/main/resources/es/gymfit/
  alta-socio.fxml           → la pantalla (abrir con Scene Builder)
  estilos.css               → paleta de 4 colores y tipografía
docs/
  DI_T67_Soto_Mantegazza_Jose.pdf            → evaluación heurística, rediseño y test con usuarios
```

## Cómo ejecutarlo

**IntelliJ IDEA:** *File › Open* → elige la carpeta del proyecto (detecta el `pom.xml`). Luego, en el panel Maven: *Plugins › javafx › javafx:run*.

**Terminal:**

```bash
mvn clean javafx:run
```

**Scene Builder:** clic derecho sobre `alta-socio.fxml` › *Open In SceneBuilder* (o ábrelo directamente desde Scene Builder).

## Qué incluye el rediseño

| Requisito | Dónde |
|---|---|
| Menús en orden estándar con atajos | Archivo · Editar · Ver · Socios · Ayuda (Ctrl+N, Ctrl+S, Ctrl+F, Ctrl+E, Ctrl+P, Ctrl+Q, F1, Supr) |
| Menú contextual ≤ 7 opciones, sin cascadas | Clic derecho en la tabla: 6 opciones, «Dar de baja…» al final y separada |
| Barra de herramientas con icono + texto + tooltip | Nuevo, Guardar, Buscar, Imprimir, Dar de baja, Ayuda |
| Control adecuado para cada dato | Radio (sexo, cuota), DatePicker (fecha), ComboBox (provincia), casillas con filtro (clases), campos con ejemplo |
| Botones bien distribuidos | «Guardar socio» destacado a la derecha; «Vaciar formulario…» a la izquierda, separado y con confirmación |
| Paleta y tipografía | #1E4F91 · #1F2933 · #F4F6F9 · #B42318, sans serif 14 px |
| Tabla con título y encabezados | «Socios registrados (n)» · Nombre · Apellidos · Cuota · Fecha de alta |
| Mensaje de error reescrito | Caja roja encima del formulario: qué ha pasado y cómo solucionarlo |

## Subir a GitHub

```bash
git init
git add .
git commit -m "Rediseño pantalla alta de socio GymFit"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/gymfit-rediseno.git
git push -u origin main
```
