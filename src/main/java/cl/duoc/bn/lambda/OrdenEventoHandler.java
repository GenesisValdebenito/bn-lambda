package cl.duoc.bn.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class OrdenEventoHandler implements RequestHandler<SQSEvent, Void> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Void handleRequest(SQSEvent evento, Context context) {
        context.getLogger().log(
                "Lambda Bodega Nube Ordenes iniciada\n");

        for (SQSEvent.SQSMessage mensaje : evento.getRecords()) {
            JsonNode body = readBody(mensaje);
            JsonNode orderId = body.path("ordenId");

            if (!"ORDEN_CREADA".equals(body.path("evento").asText())
                    || !orderId.isIntegralNumber() || !orderId.canConvertToLong()
                    || orderId.longValue() <= 0) {
                throw new IllegalArgumentException("Evento de orden inválido: " + mensaje.getMessageId());
            }

            context.getLogger().log("ORDEN_CREADA procesada ordenId=" + orderId.longValue() + "\n");
        }
        return null;
    }

    private JsonNode readBody(SQSEvent.SQSMessage mensaje) {
        try {
            return mapper.readTree(mensaje.getBody());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Mensaje SQS inválido: " + mensaje.getMessageId(), e);
        }
    }
}
