
Calculadora en Java

Descripción del proyecto

Este proyecto consiste en el desarrollo de una calculadora con interfaz gráfica utilizando Java y la biblioteca Swing. Permite realizar operaciones matemáticas básicas mediante botones y también mediante el teclado.

La aplicación incluye operaciones de suma, resta, multiplicación, división, porcentaje, cambio de signo y manejo de decimales.

El proyecto presenta dos implementaciones de la calculadora, una con la lógica integrada en la interfaz gráfica y otra que separa las responsabilidades mediante clases independientes.

Patrones de diseño aplicados

Strategy

Se implementa el patrón de diseño Strategy para separar las operaciones matemáticas de la lógica principal de la calculadora.

Las operaciones se representan mediante la interfaz `Operacion`, que define el método `aplicar()`. Cada operación concreta se registra como una estrategia independiente dentro de `MotorCalculo`.

Esto permite organizar las operaciones y facilitar la incorporación de nuevas funcionalidades sin modificar directamente el mecanismo principal de cálculo.

Clases participantes

- Operacion: interfaz que define el contrato para ejecutar operaciones matemáticas.
- MotorCalculo: contexto que administra y utiliza las diferentes estrategias de cálculo.
- CalculadoraB: interfaz gráfica que recibe las acciones del usuario y se comunica con el motor de cálculo.

Principios SOLID aplicados

SRP (Single Responsibility Principle)

Se aplica mediante la separación de responsabilidades entre `CalculadoraB`, encargada de la interfaz gráfica y los eventos del usuario, y `MotorCalculo`, encargado de procesar las operaciones matemáticas.

Clases principales

| Clase | Responsabilidad |
|---|---|
| Calculadora | Primera implementación de la calculadora con interfaz y lógica integradas. |
| CalculadoraB | Interfaz gráfica de la segunda implementación. |
| MotorCalculo | Gestiona el estado y procesa las operaciones matemáticas. |
| Operacion | Interfaz que define el comportamiento de las estrategias matemáticas. |

Tecnologías utilizadas

- Java
- Apache NetBeans
- Java Swing
- Maven
- Git
- GitHub

Funcionalidades

- Suma.
- Resta.
- Multiplicación.
- División.
- Porcentaje.
- Cambio de signo.
- Operaciones con números decimales.
- Eliminación del último dígito.
- Reinicio de la calculadora.
- Entrada de datos mediante teclado.

Integrantes:
Angy Xiomara Riofrio Saavedra.
