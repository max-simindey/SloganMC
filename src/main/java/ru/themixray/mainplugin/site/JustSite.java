package ru.themixray.mainplugin.site;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class JustSite {
    public ServerSocket server;
    public final int port;
    public final InetAddress host;

    public JustSite(int port, InetAddress host) {
        this.port = port;
        this.host = host;
    }

    public JustSite start() {
        new Thread(() -> {
            try {
                server = new ServerSocket(port,50,host);
                log("Server started at "+host+" "+port);

                while (true) {
                    Socket finalSocket = server.accept();
                    new Thread(() -> process(finalSocket)).start();
                }
            } catch (IOException ex) {
                onError(ex);
            } finally {
                if (server != null && !server.isClosed()) {
                    try {
                        server.close();
                    } catch (IOException e) {
                        onError(e);
                    }
                }
                log("Site has been shutdown!");
            }
        }).start();
        return this;
    }

    public void close() {
        try {
            server.close();
        } catch (IOException e) {
            onError(e);
        }
    }

    protected abstract void log(String text);
    protected abstract JustResponse onRequest(JustRequest req);
    protected abstract void onError(Throwable error);

    private void process(Socket socket) {
        try {
            InetAddress address = socket.getInetAddress();

            InputStream reader = socket.getInputStream();

            StringBuilder result = new StringBuilder();

            do result.append((char)reader.read());
            while (reader.available() > 0);

            String raw_request = result.toString();

            String path = "/";
            String request_type = "GET";
            String data;
            String query = null;
            Map<String,String> headers = new HashMap<>();
            Map<String,Object> params = new HashMap<>();

            List<String> req_lines = List.of(raw_request.split("\r\n"));

            String first = req_lines.get(0);
            String[] ss = first.split(" ");
            if (ss.length == 3) {
                request_type = ss[0];
                path = ss[1];
                if (path.contains("?")) {
                    ss = path.split("\\?",2);
                    path = ss[0];
                    query = ss[1];
                }
                path = URLDecoder.decode(path, StandardCharsets.UTF_8);

                path = path.replace("..","");
                path = Paths.get("/", path).normalize().toString();
            }

            for (String line : req_lines.subList(1,req_lines.size())) {
                if (line.contains(": ")) {
                    ss = line.split(": ");
                    if (ss.length != 2) {
                        socket.close();
                        return;
                    }
                    headers.put(ss[0].toLowerCase(),ss[1]);
                } else if (line.equals("")) {
                    break;
                }
            }

            address = InetAddress.getByName(headers.get("x-real-ip").split(":")[0]);

            ss = raw_request.split("\r\n\r\n",2);
            if (ss.length != 1) {
                data = ss[1];

                String contentType = headers.get("content-type");

                if (contentType != null) {
                    if (contentType.startsWith("multipart/form-data")) {
                        String boundary = "--" + contentType.substring(contentType.indexOf("boundary=") + 9) + "\r\n";
                        for (String part : data.split(boundary)) {
                            String[] lines = part.split("\r\n");
                            if (lines.length >= 3) {
                                if (lines[0].startsWith("Content-Disposition: form-data; name=\"")) {
                                    String name = lines[0].substring("Content-Disposition: form-data; name=\"".length());
                                    name = name.substring(0, name.length() - 1);
                                    String value = lines[2];
                                    params.put(name, value);
                                }
                            }
                        }
                    } else if (contentType.startsWith("application/json")) {
                        JSONObject o = new JSONObject(data);
                        for (String k : o.keySet())
                            params.put(k, o.get(k));
                    } else if (contentType.startsWith("application/x-www-form-urlencoded")) {
                        if (data.startsWith("?")) data = data.substring(1);
                        for (String s : data.split("&")) {
                            ss = s.split("=");
                            String k = URLDecoder.decode(ss[0], StandardCharsets.UTF_8);
                            String v = "";
                            if (ss.length > 1)
                                v = URLDecoder.decode(ss[1], StandardCharsets.UTF_8);
                            params.put(k, v);
                        }
                    }
                }
            } else if (query != null) {
                if (query.startsWith("?")) query = query.substring(1);
                for (String s : query.split("&")) {
                    ss = s.split("=");
                    String k = URLDecoder.decode(ss[0], StandardCharsets.UTF_8);
                    String v = URLDecoder.decode(ss[1], StandardCharsets.UTF_8);
                    params.put(k, v);
                }
            }

            String mime_type = URLConnection.getFileNameMap().getContentTypeFor(path);
            if (mime_type == null) {
                if (path.endsWith(".css")) mime_type = "text/css";
                else if (path.endsWith(".js")) mime_type = "text/javascript";
                else mime_type = "text/html";
            }

            JustResponse response = onRequest(new JustRequest(address,path,request_type,params,headers,mime_type,raw_request));

            if (response == null) {
                socket.close();
                return;
            }

            PrintStream printer = new PrintStream(socket.getOutputStream());

            printer.print("HTTP/1.1 "+response.getStatusCode()+" "+HttpStatusReasons.getReasonForStatus(response.getStatusCode())+"\r\n");
            printer.print("Content-Type: "+ mime_type +"\r\n");

            if (mime_type.split("/")[0].equals("text"))
                printer.print("Content-Encoding: UTF-8\r\n");
            else if (mime_type.split("/")[0].equals("image"))
                printer.print("Content-Disposition: inline;filename=\""+Paths.get(path).getFileName()+"\"\r\n");
            for (Map.Entry<String,String> h:response.getHeaders().entrySet())
                printer.print(h.getKey()+": "+h.getValue()+"\r\n");

            printer.print("\r\n");

            if (response.getResponseString() != null)
                printer.print(response.getResponseString());
            else if (response.getResponseStream() != null)
                response.getResponseStream().transferTo(printer);
        } catch (Throwable e) {
            onError(e);
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                onError(e);
            }
        }
    }
}
