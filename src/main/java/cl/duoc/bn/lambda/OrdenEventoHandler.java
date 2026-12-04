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
    public Void handleRequest(SQSEvent event, Context context) {
        for (SQSEvent.SQSMessage message : event.getRecords()) {
            JsonNode body = readBody(message);
            JsonNode orderId = body.path("ordenId");

            if (!"ORDEN_CREADA".equals(body.path("evento").asText())
                    || !orderId.isIntegralNumber() || !orderId.canConvertToLong()
                    || orderId.longValue() <= 0) {
                throw new IllegalArgumentException("Evento de orden inválido: " + message.getMessageId());
            }

            context.getLogger().log("ORDEN_CREADA procesada ordenId=" + orderId.longValue() + "\n");
        }
        return null;
    }

    private JsonNode readBody(SQSEvent.SQSMessage message) {
        try {
            return mapper.readTree(message.getBody());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Mensaje SQS inválido: " + message.getMessageId(), e);
        }
    }
}
