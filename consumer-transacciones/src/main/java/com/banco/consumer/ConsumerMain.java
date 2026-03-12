package com.banco.consumer;

import com.banco.model.LoteTransacciones;
import com.banco.model.Transaccion;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

public class ConsumerMain {

    private static final String GET_URL =
            "https://hly784ig9d.execute-api.us-east-1.amazonaws.com/default/transacciones";

    private static final String POST_URL =
            "https://7e0d9ogwzd.execute-api.us-east-1.amazonaws.com/default/guardarTransacciones";

    private static final String RABBIT_HOST = "localhost";

    private static final String NOMBRE = "Hector Luis Gustavo Mellado Sarceño";
    private static final String CARNET = "0905-23-796";
    private static final String CORREO = "hmellados@miumg.edu.gt";
    public static void main(String[] args) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Set<String> bancos = obtenerBancos(mapper);
            escucharColas(bancos, mapper);
        } catch (Exception e) {
            System.err.println("Error en Consumer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Set<String> obtenerBancos(ObjectMapper mapper) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GET_URL))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("No se pudo obtener bancos: " + response.body());
        }

        LoteTransacciones lote = mapper.readValue(response.body(), LoteTransacciones.class);

        Set<String> bancos = new LinkedHashSet<>();
        for (Transaccion t : lote.getTransacciones()) {
            bancos.add(t.getBancoDestino());
        }

        System.out.println("Bancos detectados: " + bancos);
        return bancos;
    }
    private static void escucharColas(Set<String> bancos, ObjectMapper mapper) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RABBIT_HOST);

        Connection connection = factory.newConnection();

        for (String banco : bancos) {
            Channel channel = connection.createChannel();

            channel.queueDeclare(banco, true, false, false, null);
            channel.basicQos(1);

            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                long tag = delivery.getEnvelope().getDeliveryTag();
                String json = new String(delivery.getBody(), StandardCharsets.UTF_8);

                try {
                    System.out.println("Mensaje recibido en " + banco + ": " + json);

                    Transaccion transaccion = mapper.readValue(json, Transaccion.class);

                    boolean exito = enviarPost(transaccion, mapper);

                    if (!exito) {
                        System.out.println("Primer intento falló, reintentando...");
                        exito = enviarPost(transaccion, mapper);
                    }

                    if (exito) {
                        channel.basicAck(tag, false);
                        System.out.println("ACK enviado.");
                    } else {
                        channel.basicNack(tag, false, true);
                        System.out.println("Mensaje reencolado.");
                    }

                } catch (Exception e) {
                    System.err.println("Error procesando mensaje: " + e.getMessage());
                    channel.basicNack(tag, false, true);
                }
            };

            channel.basicConsume(banco, false, deliverCallback, consumerTag -> {});
            System.out.println("Escuchando cola: " + banco);
        }

        new CountDownLatch(1).await();
    }
    private static boolean enviarPost(Transaccion transaccion, ObjectMapper mapper) {
        try {
            HttpClient client = HttpClient.newHttpClient();

            ObjectNode bodyNode = mapper.valueToTree(transaccion);
            bodyNode.put("nombre", NOMBRE);
            bodyNode.put("carnet", CARNET);
            bodyNode.put("correo", CORREO);
            String body = mapper.writeValueAsString(bodyNode);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(POST_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("POST status: " + response.statusCode());
            System.out.println("POST body: " + response.body());

            return response.statusCode() >= 200 && response.statusCode() < 300;

        } catch (Exception e) {
            System.err.println("Error en POST: " + e.getMessage());
            return false;
        }
    }
}