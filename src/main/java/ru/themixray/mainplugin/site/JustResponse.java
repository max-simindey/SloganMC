package ru.themixray.mainplugin.site;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class JustResponse {
    private int statusCode;
    private String responseString;
    private InputStream responseStream;
    private Map<String,String> headers;

    public int getStatusCode() {
        return this.statusCode;
    }

    public String getResponseString() {
        return this.responseString;
    }

    public InputStream getResponseStream() {
        return this.responseStream;
    }

    public Map<String,String> getHeaders() {
        return this.headers;
    }

    public void setStatusCode(int v) {
        this.statusCode = v;
    }

    public void setResponseString(String v) {
        this.responseString = v;
    }

    public void setResponseStream(InputStream v) {
        this.responseStream = v;
    }

    public void setHeaders(Map<String,String> v) {
        this.headers = v;
    }

    public static JustResponse ofString(String response) {
        return new Builder().response(response).build();
    }

    public static class Builder {
        private int statusCode = 200;
        private String responseString = null;
        private InputStream responseStream = null;
        private Map<String,String> headers = new HashMap<>();

        public Builder statusCode(int v) {
            this.statusCode = v;
            return this;
        }

        public Builder response(String v) {
            if (this.responseStream != null)
                return this;
            this.responseString = v;
            return this;
        }

        public Builder response(InputStream v) {
            if (this.responseString != null)
                return this;
            this.responseStream = v;
            return this;
        }

        public Builder header(String k, String v) {
            this.headers.put(k,v);
            return this;
        }

        public JustResponse build() {
            JustResponse resp = new JustResponse();
            resp.setHeaders(headers);
            resp.setResponseStream(responseStream);
            resp.setResponseString(responseString);
            resp.setStatusCode(statusCode);
            return resp;
        }
    }
}
