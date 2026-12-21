package ru.themixray.mainplugin.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public abstract class SocketMessaging {
    public static final String PASSWORD = SOCKET_MESSAGING_PASSWORD;
    public static final int VELOCITY_PORT = 55550;
    public static final int PLAY_PORT = 55555;

    private ServerSocket server;
    private Thread server_thread;
    private Set<Socket> connected;
    private boolean started;
    private int server_port;

    public SocketMessaging(int server_port) {
        this.server_port = server_port;
        this.connected = new HashSet<>();
        this.started = false;

        try {
            server = new ServerSocket(server_port);
            serverStart();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void serverStart() {
        server_thread = new Thread(() -> {
            while (!server.isClosed()) {
                try {
                    started = true;
                    Socket sock = server.accept();
                    new Thread(() -> serverProcess(sock)).start();
                } catch (IOException ignored) {}
            }
        });
        server_thread.start();
    }

    private void serverProcess(Socket sock) {
        connected.add(sock);

        try {
            PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream()));

            String message = in.readLine();
            if (message != null) {
                String recv = onRecv(messageToList(message));
                out.println(Objects.requireNonNullElse(recv, "NULL"));
            }
        } catch (IOException ignored) {}

        try {
            sock.close();
        } catch (IOException ignored) {}

        connected.remove(sock);
    }

    public abstract String onRecv(List<String> msg);

    private static String listToMessage(List<String> l) {
        StringBuilder b = new StringBuilder();
        for (String s:l) {
            b.append(s
                    .replace("&","\\AN")
                    .replace("\n","\\NL"));
            b.append("&");
        }
        return b.toString();
    }

    private static List<String> messageToList(String m) {
        List<String> l = new ArrayList<>();
        for (String s:m.split("&")) {
            l.add(s.replace("\\AN","&")
                    .replace("\\NL","\n"));
        }
        return l;
    }

    public String sendMessage(int port, List<String> msg) {
        try {
            Socket client = new Socket((String) null, port);
            PrintWriter client_out = new PrintWriter(client.getOutputStream(),true);
            BufferedReader client_in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            client_out.println(listToMessage(msg));
            String resp = client_in.readLine();
            if (resp.equals("NULL")) resp = null;
            client.close();
            return resp;
        } catch (IOException ignored) {}
        return null;
    }

    public String sendMessage(int port, String... msg) {
        return sendMessage(port,List.of(msg));
    }

    public void close() {
        try {
            server.close();
            server_thread.join();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public ServerSocket getServerSocket() {
        return server;
    }

    public Set<Socket> getConnected() {
        return connected;
    }

    public boolean isStarted() {
        return started;
    }
}