# Práctica 4 | Carga masiva de clientes

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Oracle](https://img.shields.io/badge/Oracle-F80000?style=flat-square&logo=oracle&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)

## Descripción

API REST desarrollada con Spring Boot para realizar la carga masiva de clientes desde archivos Excel (.xlsx), aplicando validaciones de estructura, campos obligatorios y reglas de negocio.

La aplicación permite procesar registros de manera independiente, almacenar clientes y números de teléfono válidos en una base de datos Oracle y generar un informe detallado de los errores encontrados durante la carga.

## Tecnologías utilizadas

- Java
- Spring Boot
- Spring Data JPA
- Oracle Database
- Apache POI
- Maven
- Postman
- SonarQube for IDE
- Git y GitHub

## Arquitectura del proyecto

El proyecto está organizado mediante una arquitectura por capas, separando las responsabilidades de cada componente.

| Paquete | Responsabilidad |
|---|---|
| `ws` | Controladores REST y gestión de respuestas HTTP. |
| `service` | Procesamiento de archivos y lógica de negocio. |
| `component` | Validaciones de archivos y registros. |
| `repository` | Acceso a la base de datos mediante Spring Data JPA. |
| `entity` | Entidades correspondientes al modelo relacional. |
| `dto` | Transferencia de información entre componentes. |
| `exception` | Excepciones personalizadas. |

## Modelo de datos

La aplicación utiliza dos entidades principales:

- **Cliente:** almacena los datos personales, identificadores, fecha de nacimiento y edad del cliente.
- **Numero:** almacena los números de teléfono asociados a un cliente.

La relación entre ambas entidades es de muchos a uno (`@ManyToOne`), permitiendo que un cliente tenga cero, uno o varios números de teléfono.

## Endpoint

**POST `/clientes/carga`**

Permite cargar un archivo Excel mediante una solicitud HTTP de tipo `multipart/form-data`.

| Parámetro | Tipo | Obligatorio |
|---|---|---|
| `archivo` | MultipartFile (.xlsx) | Sí |

### Estructura del archivo Excel

El archivo debe contener ocho columnas en el siguiente orden. La primera fila corresponde a los encabezados y no se procesa como un registro.

| Columna | Campo | Obligatorio |
|---:|---|:---:|
| 1 | NIT | Sí |
| 2 | DPI | Sí |
| 3 | Primer nombre | Sí |
| 4 | Segundo nombre | No |
| 5 | Primer apellido | Sí |
| 6 | Segundo apellido | No |
| 7 | Fecha de nacimiento | Sí |
| 8 | Teléfonos | No |

Los números de teléfono deben separarse mediante el carácter pipe (`|`) cuando exista más de uno.

Ejemplo: `54236578|59872357`

## Validaciones y reglas de negocio

### Archivo

- Extensión y formato real correspondientes a un archivo `.xlsx`.
- Existencia de una hoja de trabajo.
- Estructura de ocho columnas.
- Encabezados no vacíos.

### NIT y DPI

- Campos obligatorios.
- Validación matemática de identificadores guatemaltecos.
- DPI compuesto por exactamente trece dígitos.
- Detección de duplicados dentro del archivo mediante `HashSet`.
- Detección de duplicados en Oracle mediante Spring Data JPA.
- Almacenamiento de identificadores como texto.
- Normalización del NIT para mantener comparaciones consistentes.

### Datos personales

- Primer nombre y primer apellido obligatorios.
- Segundo nombre y segundo apellido opcionales.
- Fecha de nacimiento obligatoria con formato `dd/MM/yyyy`.
- Validación estricta de fechas mediante `DateTimeFormatter`.
- Cálculo automático de edad mediante `LocalDate` y `Period`, utilizando la zona horaria `America/Guatemala`.

### Teléfonos

- Campo opcional.
- Cada teléfono debe contener exactamente ocho dígitos.
- Validación y almacenamiento individual de cada número.
- Los teléfonos inválidos se reportan sin impedir el almacenamiento del cliente y sus teléfonos válidos.

## Flujo de procesamiento

1. Recepción del archivo mediante el controlador REST.
2. Validación del formato y estructura del Excel.
3. Lectura de los registros mediante Apache POI.
4. Validación de campos obligatorios y reglas de negocio.
5. Detección de identificadores duplicados.
6. Conversión de los registros válidos a entidades.
7. Cálculo de edad y almacenamiento del cliente.
8. Validación y almacenamiento individual de teléfonos.
9. Generación del informe final de procesamiento.

## Respuestas HTTP

| Código | Estado | Descripción |
|---:|---|---|
| 200 | OK | Archivo procesado, incluso si contiene errores de validación individuales. |
| 400 | Bad Request | Estructura del archivo incorrecta. |
| 415 | Unsupported Media Type | Formato de archivo no admitido. |
| 500 | Internal Server Error | Error inesperado durante el procesamiento. |

### Ejemplo de respuesta

```json
{
    "mensaje": "Carga masiva finalizada",
    "totalRegistros": 3,
    "registrosGuardados": 2,
    "registrosRechazados": 1,
    "errores": [
        {
            "fila": 2,
            "mensaje": "8456789 No es un número válido, no fue guardado."
        },
        {
            "fila": 4,
            "mensaje": "El campo 'Primer Nombre' es obligatorio."
        }
    ]
}
```

Los contadores corresponden a registros de clientes. Los errores de teléfonos se incluyen en el informe sin incrementar el contador de clientes rechazados cuando el cliente fue almacenado correctamente.

## Ejecución del proyecto

### Requisitos previos

- JDK compatible con la versión definida en `pom.xml`.
- Maven.
- Instancia de Oracle Database.
- Esquema de base de datos con las tablas y secuencias correspondientes.

### Configuración

Configurar la conexión a Oracle en las propiedades de Spring Boot utilizando las credenciales del entorno local.

Las credenciales de acceso a la base de datos no deben publicarse en el repositorio.

### Iniciar la aplicación

```bash
mvn spring-boot:run
```

### Realizar una carga desde Postman

1. Crear una solicitud de tipo POST.
2. Utilizar la URL `http://localhost:8081/clientes/carga`.
3. Seleccionar la pestaña Body.
4. Seleccionar `form-data`.
5. Agregar la clave `archivo` de tipo File.
6. Seleccionar el archivo Excel.
7. Enviar la solicitud.

## Archivos de prueba

El directorio `examples/` contiene dos archivos Excel para verificar el funcionamiento de la API.

| Archivo | Registros totales | Guardados | Rechazados | Errores |
|---|---:|---:|---:|---:|
| `01_carga_masiva_final.xlsx` | 3 | 2 | 1 | 2 |
| `datos_practica_4.xlsx` | 3 | 0 | 3 | 5 |

### Carga masiva final

Permite comprobar el almacenamiento de clientes válidos, el rechazo de registros inválidos, el cálculo automático de edad, los teléfonos opcionales y el almacenamiento parcial de teléfonos cuando alguno no cumple con el formato requerido.

### Datos originales de la práctica

Corresponde al archivo de ejemplo de la Práctica 4. Contiene identificadores que no superan las validaciones matemáticas de NIT y DPI, por lo que sus registros son rechazados.

Ambos archivos deben devolver HTTP 200, ya que su formato y estructura son correctos y los errores corresponden a validaciones de datos.

Los resultados esperados presuponen que la base de datos se encuentra inicialmente vacía. Se recomienda limpiar los datos de prueba entre ejecuciones para evitar errores adicionales por identificadores duplicados.

## Calidad del código

Durante el desarrollo se aplicaron las siguientes prácticas:

- Separación de responsabilidades.
- Inyección de dependencias mediante constructor.
- Manejo de excepciones personalizadas.
- Gestión automática de recursos mediante try-with-resources.
- Documentación mediante Javadoc.
- Refactorización mediante Extract Method.
- Análisis estático con SonarQube for IDE.
- Control de versiones mediante commits incrementales.

La funcionalidad fue verificada mediante pruebas manuales de integración utilizando Postman y Oracle SQL Developer.

## Autor

**Alejandro Pérez**

Práctica 4 · Desarrollo de aplicaciones con Spring Boot
