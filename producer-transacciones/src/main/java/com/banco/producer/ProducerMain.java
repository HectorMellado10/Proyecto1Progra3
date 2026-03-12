package com.banco.producer;

import com.banco.model.LoteTransacciones;
import com.banco.model.Transaccion;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ProducerMain {

    private static final String GET_URL =
            "https://hly784ig9d.execute-api.us-east-1.amazonaws.com/default/transacciones";

    private static final String RABBIT_HOST = "localhost";

    private static final AMQP.BasicProperties PROPIEDADES =
            new AMQP.BasicProperties.Builder()
                    .contentType("application/json")
                    .deliveryMode(2)
                    .build();

    public static void main(String[] args) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            LoteTransacciones lote = obtenerLote(mapper);

            if (lote == null || lote.getTransacciones() == null || lote.getTransacciones().isEmpty()) {
                System.out.println("No hay transacciones para procesar.");
                return;
            }

            enviarTransacciones(lote, mapper);

            System.out.println("Producer terminado correctamente.");

        } catch (Exception e) {
            System.err.println("Error en Producer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static LoteTransacciones obtenerLote(ObjectMapper mapper) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GET_URL))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        System.out.println("Consultando endpoint GET...");

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("GET status: " + response.statusCode());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Error en GET: " + response.body());
        }

        return mapper.readValue(response.body(), LoteTransacciones.class);
    }

    private static void enviarTransacciones(LoteTransacciones lote, ObjectMapper mapper) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RABBIT_HOST);

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            System.out.println("Conectado a RabbitMQ.");

            for (Transaccion transaccion : lote.getTransacciones()) {
                String cola = transaccion.getBancoDestino();

                channel.queueDeclare(cola, true, false, false, null);

                String json = mapper.writeValueAsString(transaccion);

                channel.basicPublish("", cola, PROPIEDADES, json.getBytes(StandardCharsets.UTF_8));

                System.out.println("Enviada transacción " + transaccion.getIdTransaccion()
                        + " a cola " + cola);
            }
        }
    }
}