package com.clientside;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SocketClient {


    private static final Logger logger =

            Logger.getLogger(SocketClient.class.getName());

    public static void main(String[] args) {

        try {

            Socket socket = new Socket("localhost", 4001);
            logger.info("Connected to server at localhost:4001");


            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {

                        if ("exit".equalsIgnoreCase(msg)) {
                            logger.warning("Server terminated the connection");
                            socket.close();
                            break;
                        }

                        logger.info("Message from server: " + msg);
                    }
                } catch (IOException e) {
                    logger.log(Level.SEVERE, "Error while receiving server message", e);
                }
            }).start();

            String clientMsg;
            while (true) {
                clientMsg = console.readLine();

                if ("exit".equalsIgnoreCase(clientMsg)) {
                    out.write("exit");
                    out.newLine();
                    out.flush();
                    logger.warning("Client shutting down connection");
                    socket.close();
                    break;
                }

                out.write(clientMsg);
                out.newLine();
                out.flush();
                logger.info("Message sent to server: " + clientMsg);
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Client error occurred", e);
        }
    }
}
