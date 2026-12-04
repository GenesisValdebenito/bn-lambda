# BN Lambda

Consume eventos `ORDEN_CREADA` desde SQS y registra el ID de la orden en CloudWatch.

## Obtener el JAR

En GitHub abre **Actions → Empaquetar Lambda**, selecciona una ejecución exitosa y descarga el artefacto **bn-lambda**. Descomprime el archivo y usa `bn-lambda-1.0.0.jar`.

Si tienes Java 17 o superior y Maven, también puedes ejecutar `mvn clean verify`. El JAR queda en `target/bn-lambda-1.0.0.jar`.

## Configurar en AWS

1. En Lambda crea o selecciona la función en la misma región que la cola.
2. Elige el runtime **Java 17** y un rol de ejecución autorizado para leer y eliminar mensajes de esa cola y escribir en CloudWatch Logs.
3. En **Code** sube `bn-lambda-1.0.0.jar` desde **Upload from → .zip or .jar file**.
4. En **Runtime settings → Edit**, configura el handler `cl.duoc.bn.lambda.OrdenEventoHandler::handleRequest`.
5. En **Add trigger → SQS**, selecciona la cola que creaste y habilita el disparador. Para la prueba inicial puedes usar un tamaño de lote de 1.

## Prueba

En SQS, abre tu cola y envía este mensaje desde **Send and receive messages**:

```json
{"evento":"ORDEN_CREADA","ordenId":123}
```

En **Lambda → Monitor → View CloudWatch logs**, busca `ORDEN_CREADA procesada ordenId=123`. Luego prueba con un evento que publique el microservicio Órdenes y compara el ID en ambos sistemas.
