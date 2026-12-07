# Decisiones de Diseño e Implementación

## Semana 1 · Programación funcional en Java
### Arquitectura

Se implementó una arquitectura limpia multimódulo con el objetivo de lograr una mejor separación de responsabilidades entre las diferentes capas de la aplicación. Esta estructura permite mantener dependencias controladas entre módulos, facilita el mantenimiento del código y promueve pruebas más centralizadas y enfocadas en la responsabilidad específica de cada componente.

### Modelado del Dominio

Los modelos de dominio fueron desarrollados utilizando records de Java, favoreciendo la inmutabilidad de la información. De esta manera, se evita la modificación o sobrescritura accidental de los datos una vez creados, garantizando una mayor consistencia del modelo de negocio.

### Manejo Funcional de Resultados

Se incorporaron los métodos por defecto map y flatMap dentro de la interfaz sellada (sealed interface) Resultado. Esto permite centralizar la transformación y encadenamiento de operaciones sobre los resultados, evitando la repetición de estructuras switch en cada caso de uso y promoviendo un enfoque más declarativo y funcional.

### Centralización de Recargos

Se creó una clase final llamada MotorRecargos, responsable de centralizar la aplicación de los recargos de una cotización. Esta clase contiene una colección de reglas mínimas de recargo que son evaluadas de forma estandarizada durante el proceso de cálculo.

Cuando sea necesario agregar nuevas reglas, únicamente se deberá añadir la nueva función a la lista existente, permitiendo la extensión del comportamiento sin modificar la lógica ya implementada. Esta decisión favorece el cumplimiento del principio Open/Closed (SOLID).

### Configuración Externa de la Tasa Base

Se definió que el valor de tasaBase, utilizado para calcular la prima base de una cotización, sea configurable a través del archivo application.yml. Esto permite ajustar el comportamiento de la aplicación sin necesidad de realizar cambios en el código fuente ni generar nuevas compilaciones.

### Manejo de Errores y Validaciones

Se decidió que únicamente los modelos de dominio puedan lanzar excepciones. Estas excepciones no representan reglas de negocio incumplidas, sino errores relacionados con la construcción incorrecta de una entidad o valor de dominio.

Por otro lado, las validaciones asociadas al negocio se gestionan mediante el tipo genérico Resultado, evitando el uso de excepciones para escenarios esperados y facilitando un flujo de procesamiento más explícito y controlado.

### Adaptador de Datos para Pruebas

Se implementó un adaptador estático con datos simulados en memoria, sin conexión a fuentes de datos externas. Su propósito es permitir la validación del flujo completo de la aplicación durante el desarrollo y las pruebas sin depender de infraestructura adicional.

### Exposición de la Aplicación

Se desarrollaron endpoints REST en la capa de infraestructura con el fin de exponer la funcionalidad de la aplicación y facilitar su ejecución, validación y pruebas mediante herramientas como Postman o cualquier cliente HTTP compatible.

## Semana 2 · Project Reactor

### Contrato en casos de uso
Se mantiene el envoltorio Resultado dentro de Mono para separar los errores técnicos (gestionados por el flujo reactivo) de los fallos esperados de reglas de negocio, evitando el uso de excepciones como control de flujo.
