package ru.themixray.mainplugin.site;

import java.net.InetAddress;
import java.util.Map;

public class JustRequest {
    private final InetAddress address;
    private final String path;
    private final String type;
    private final Map<String,Object> params;
    private final Map<String,String> headers;
    private final String content_type;
    private final String raw_request;

    public JustRequest(InetAddress address,
                       String path, String type,
                       Map<String,Object> params,
                       Map<String,String> headers,
                       String content_type,
                       String raw_request) {
        this.address = address;
        this.path = path;
        this.type = type;
        this.params = params;
        this.headers = headers;
        this.content_type = content_type;
        this.raw_request = raw_request;
    }

    public InetAddress getAddress() {
        return address;
    }
    public String getPath() {
        return path;
    }
    public String getRequestType() {
        return type;
    }
    public Map<String,Object> getParams() {
        return params;
    }
    public Map<String,String> getHeaders() {
        return headers;
    }
    public String getMimeType() {
        return content_type;
    }
    public String getRawRequest() {
        return raw_request;
    }


    public Object getParam(String key) {
        return params.get(key);
    }
    public String getHeader(String key) {
        return headers.get(key.toLowerCase());
    }
}
