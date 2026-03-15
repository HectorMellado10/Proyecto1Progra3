# Proyecto1Progra3

//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
IMPORTANTE: no subi el link de la branch a canvas por un error mio, pero en este proyecto esta subido, solo cambie de la branch main a la branch "parcial-cambios"
///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

Link al video sobre mi proyecto: https://drive.google.com/file/d/1gyACu_9t0v7n6_ll27nvZ902iRDt7PvS/view?usp=sharing

Proyecto desarrollado en **Java 17** con **Maven**, **RabbitMQ** y consumo de APIs HTTP, realizado para el curso de **Programación 3**.

## Descripción general

Este proyecto implementa un flujo **Producer / Consumer** para el procesamiento de transacciones bancarias.

Arquitectura del sistema:

**API GET → Producer → RabbitMQ → Consumer → API POST**

El sistema obtiene un lote de transacciones desde un endpoint externo, las separa en colas según el banco destino y posteriormente un consumidor procesa cada transacción para enviarla a un endpoint POST, agregando la información requerida del estudiante.

## Objetivo del proyecto

Desarrollar una solución distribuida básica utilizando colas de mensajería, donde:

- El **Producer** obtiene transacciones desde una API GET.
- Cada transacción se publica en una cola correspondiente al **banco destino**.
- El **Consumer** escucha las colas generadas.
- Cada transacción consumida se envía a una API POST.
- Antes del POST, se agregan los datos del estudiante:
  - nombre
  - carnet
  - correo
- Se utiliza confirmación manual de mensajes (**ACK manual**).
- Si una transacción falla, no debe perderse.
- Se implementa control de duplicados en el consumer.

## Tecnologías utilizadas

- **Java 17**
- **Maven**
- **RabbitMQ**
- **Jackson Databind**
- **Java HttpClient**
- **Eclipse IDE**

  ## Estructura del proyecto

El repositorio contiene dos proyectos Maven:

### `producer-transacciones`
Obtiene las transacciones desde la API GET y las publica en RabbitMQ.

### `consumer-transacciones`
Consume los mensajes desde RabbitMQ, valida duplicados y envía las transacciones a la API POST.

## Modelo de datos

Se trabajó con las siguientes clases:

- Referencias
- Detalle
- Transaccion
- LoteTransacciones

  ## Endpoints utilizados

### GET de transacciones
https://hly784ig9d.execute-api.us-east-1.amazonaws.com/default/transacciones

### POST de transacciones procesadas
https://7e0d9ogwzd.execute-api.us-east-1.amazonaws.com/default/guardarTransacciones

## Clase principal del Producer

com.banco.producer.ProducerMain

- Consume el endpoint GET.
- Agrupa transacciones por banco destino.
- Crea colas por banco si no existen.
- Publica mensajes persistentes en RabbitMQ.

  ## Clase principal del Consumer

  com.banco.consumer.ConsumerMain

- Obtiene los bancos desde la API GET.
- Escucha múltiples colas, una por banco.
- Consume mensajes JSON desde RabbitMQ.
- Agrega `nombre`, `carnet` y `correo` antes del POST.
- Usa ACK manual y reintento básico.

  ## Control de duplicados

Se implementó una validación por `idTransaccion` en el consumer:

- Si el ID ya fue procesado, no se envía al POST.
- La transacción se redirige a `cola_duplicados`.
- Si el ID es nuevo, el flujo continúa normalmente.

También se registra en consola:
- Cola atendida
- ID recibido
- Estado de la transacción
- Cola destino

  ## Ejercicios adicionales

Se incluyeron dos métodos de lógica en Java:

- score(int[] numbers)
- secondMinMax(int[] numbers)

### Complejidad de `score(int[] numbers)`
- Temporal: O(n)
- Espacial: O(1)

  ## Autor

**Hector Luis Gustavo Mellado Sarceño**  
Programación 3
