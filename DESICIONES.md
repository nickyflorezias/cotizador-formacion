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

### Módulo lab

Se crearon dos nuevos módulos *:reactor-lab* y *:masive-pressure-lab* para poder realizar las pruebas de ejecución bloquante con BlockHound y crear la demostración de Procesar un lote de 100.000 cotizaciones como lo indica para el día 4 y 5.

### Adapter
Se decidió crear el *TarifarioAdapter* dentro de mi Driven Adapter local para simular información creada manualmente sin necesidad de conectar una fuente de datos externa, el cual facilita la simulación del fallo del tarifario de un 30% con su backoff exponencial para que vaya aumentando el tiempo de los reitentos, además se decidió que el tipo de retorno cuando agotó el limite de reintentos y continua fallando con respuesta degradada *Mono.empty()* para permitir continuar el flujo con el resto de las aseguradoras para no cortar el flujo.

### Dominio

Se decidió cambiar el dominio de las cotizaciones añadiendo la aseguradora, el negocio cambió para añadir la entidad **Aseguradora** la cual tiene propiedades personalizadas como la tasa del valor comercial del vehiculo para calcular su primaBase; además cada aseguradora tiene su precio de recargos independientes y puede tener menos o más recargos que otras aseguradoras.

#### Recargos

Se decidió que la lista de recargos ya exista dentro de la aplicación pero con valores personalizados, lo único que se queda fijo es el concepto y su validación (lambda) la cual ya está definida en el Enum de **CRITERIO**, permitiendo así la expansión sin modificación, en caso de añadir un nuevo recargo es necesario un nuevo despliegue, se hizo así debido a que la lista de recargos no es muy variable y se definió según reglas de negocio.

### Controller
Se creó un endpoint en el controlador de Cotizaciones */masive-cotizaciones* el cual cotiza 100_000 cotizaciones siguiendo todo el flujo de la aplicación buscando por cada una la mejor aseguradora para su vehiculo.

NOTA: Es necesario comentar la validación de BlockHound para ejecutar ese endpoint debido a que el controlador aún no usa Reactor (WebFlux) por lo tanto se hizo de forma bloqueando conviertiendo el flujo Flux<> en List<>.