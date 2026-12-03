# Cotizador de Seguros

## Requisitos

- Java 21
- Gradle 8.x

Verificar las versiones instaladas:

```bash
java -version
gradle -version
```

---

## Ejecutar la aplicación

Desde la raíz del proyecto:

### Linux / Mac

```bash
./gradlew bootRun
```

### Windows

```bash
gradlew.bat bootRun
```

Si el proyecto tiene un Entry Point de tipo REST siguiendo el scaffold de Bancolombia, también puede ejecutarse desde el IDE iniciando la clase principal de Spring Boot.

---

## Ejecutar las pruebas unitarias

Para ejecutar todas las pruebas del proyecto:

### Linux / Mac

```bash
./gradlew test
```

### Windows

```bash
gradlew.bat test
```

Al finalizar debe mostrarse:

```text
BUILD SUCCESSFUL
```

---

## Verificar cobertura de pruebas con JaCoCo

Generar el reporte de cobertura:

### Linux / Mac

```bash
./gradlew test jacocoTestReport
```

### Windows

```bash
gradlew.bat test jacocoTestReport
```

---

## Ubicación del reporte

Una vez generado, abrir el archivo:

```text
build/reports/jacoco/test/html/index.html
```

En proyectos multi-módulo el reporte se genera dentro del módulo correspondiente:

```text
<modulo>/build/reports/jacoco/test/html/index.html
```

Ejemplo:

```text
usecase/build/reports/jacoco/test/html/index.html
```

---

## Verificación de cobertura mínima

Si el proyecto tiene habilitada la tarea de validación de cobertura:

```bash
./gradlew jacocoTestCoverageVerification
```

o

```bash
gradlew.bat jacocoTestCoverageVerification
```

La construcción fallará si la cobertura no cumple las reglas configuradas.

---

## Construir el proyecto

Para compilar, ejecutar pruebas y generar los artefactos:

### Linux / Mac

```bash
./gradlew clean build
```

### Windows

```bash
gradlew.bat clean build
```

Los artefactos generados se encontrarán en los directorios `build/` de cada módulo.