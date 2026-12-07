Calculadora en Java

Integrantes

- Moran Burneo, Jesus Rodrigo
- Riofrio Saavedra, Angy Xiomara
- Gomez Moran, Sandro del Piero

Problema

Queremos una calculadora con ventana que haga operaciones básicas con el mouse o con el teclado.

Si en un programa se mezcla la ventana con las cuentas, el código se vuelve difícil de entender y de cambiar. Por ejemplo, para agregar una operación nueva hay que tocar el código principal y se puede dañar lo que ya funcionaba.

Para resolverlo, hicimos la calculadora con Java y Swing de dos maneras:

1. Calculadora: la ventana y las cuentas están juntas en una sola clase.
2. CalculadoraB: cada clase hace una sola tarea. Aquí aplicamos el patrón Strategy y el principio SRP.

Funcionalidades

- Suma, resta, multiplicación y división
- Porcentaje
- Cambio de signo
- Números decimales
- Borrar el último dígito
- Reiniciar la calculadora
- Uso del teclado

Patrones aplicados

Strategy

Este patrón permite que cada operación matemática sea una pieza separada, en lugar de estar dentro del código principal.

- Cada operación (suma, resta, etc.) se guarda como una estrategia.
- Todas siguen la misma interfaz, Operacion, que tiene el método aplicar().
- MotorCalculo elige la operación que corresponde y la ejecuta.

Ventaja: para agregar una operación nueva solo se registra una más, sin cambiar el resto del código.

| Operacion | Interfaz: define cómo debe ser cualquier operación. |
| MotorCalculo | Guarda las operaciones y usa la que se necesita. |
| CalculadoraB | La ventana: recibe lo que presiona el usuario y se lo pasa al motor. |

Principio SOLID: SRP (Responsabilidad única)

Cada clase debe encargarse de una sola cosa.

- CalculadoraB: solo se encarga de la ventana y de lo que hace el usuario.
- MotorCalculo: solo se encarga de las cuentas.

Diagrama de clases

```mermaid
classDiagram
    class Calculadora {
        -JTextField pantalla
        +main(String[] args)
    }
    class CalculadoraB {
        -JTextField pantalla
        -MotorCalculo motor
        -enviar(String tecla)
        +main(String[] args)
    }
    class MotorCalculo {
        -Map~String, Operacion~ operaciones
        -String pantalla
        -BigDecimal acumulado
        -String operador
        -boolean nuevoNumero
        +registrar(String simbolo, Operacion op)
        +tecla(String t)
        +pantalla() String
    }
    class Operacion {
        <<interface>>
        +aplicar(BigDecimal a, BigDecimal b) BigDecimal
    }

    CalculadoraB --> MotorCalculo : usa
    MotorCalculo o-- Operacion : estrategias
```

Calculadora va sola en el diagrama porque tiene su propia lógica y no usa las otras clases.

Qué hace cada clase

| Calculadora | Primera versión: ventana y cuentas en la misma clase. |
| CalculadoraB | La ventana de la segunda versión. |
| MotorCalculo | Guarda lo que se escribe y hace las cuentas. |
| Operacion | Interfaz que define cómo debe ser una operación. |

Tecnologías utilizadas

- Java
- Apache NetBeans
- Java Swing
- Maven
- Git
- GitHub

Instrucciones para ejecutar el programa

Qué necesitas

- Java JDK 14 o superior
- Apache NetBeans 

Con NetBeans

1. Descarga el proyecto:
   También puedes descargar el ZIP y descomprimirlo.
2. En NetBeans, ve a File → Open Project y elige la carpeta del proyecto.
3. Haz clic derecho en el archivo que quieras probar y elige Run File:
   - Calculadora.java: primera versión.
   - CalculadoraB.java: segunda versión, con Strategy y SRP.
4. Se abre la ventana de la calculadora.

Con la terminal


Cómo se usa

- Con el mouse: presiona los botones.
- Con el teclado:
  - Números, y los símbolos + - * / %
  - Punto o coma para los decimales
  - Enter o = para ver el resultado
  - Backspace para borrar el último dígito
  - Esc para reiniciar
