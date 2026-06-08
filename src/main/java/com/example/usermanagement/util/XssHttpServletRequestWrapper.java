package com.example.usermanagement.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * 自定义 HttpServletRequest 包装器，对请求中的参数、Header、JSON Body 进行 XSS 清理。
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    private final byte[] jsonBody;
    private final boolean hasJsonBody;
    private static final Safelist SAFELIST = Safelist.relaxed();

    public XssHttpServletRequestWrapper(HttpServletRequest request) throws IOException {
        super(request);
        if (isJsonRequest(request)) {
            String body = readBody(request);
            String sanitizedBody = sanitizeJsonBody(body);
            this.jsonBody = sanitizedBody != null
                    ? sanitizedBody.getBytes(StandardCharsets.UTF_8)
                    : new byte[0];
            this.hasJsonBody = true;
        } else {
            this.jsonBody = null;
            this.hasJsonBody = false;
        }
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return sanitize(value);
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        String[] sanitizedValues = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            sanitizedValues[i] = sanitize(values[i]);
        }
        return sanitizedValues;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> parameterMap = super.getParameterMap();
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            String[] values = entry.getValue();
            if (values == null) {
                continue;
            }
            for (int i = 0; i < values.length; i++) {
                values[i] = sanitize(values[i]);
            }
        }
        return parameterMap;
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        return sanitize(value);
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        if (!hasJsonBody || jsonBody == null) {
            return super.getInputStream();
        }

        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(jsonBody);
        return new ServletInputStream() {
            @Override
            public int read() {
                return byteArrayInputStream.read();
            }

            @Override
            public boolean isFinished() {
                return byteArrayInputStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                // no-op
            }
        };
    }

    @Override
    public BufferedReader getReader() throws IOException {
        if (!hasJsonBody || jsonBody == null) {
            return super.getReader();
        }
        return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
    }

    private boolean isJsonRequest(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().contains("application/json");
    }

    private String readBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private String sanitizeJsonBody(String body) {
        if (body == null || body.isEmpty()) {
            return body;
        }
        String trimmed = body.trim();
        try {
            if (trimmed.startsWith("{")) {
                JSONObject jsonObject = JSON.parseObject(trimmed);
                sanitizeJsonObject(jsonObject);
                return jsonObject.toJSONString();
            } else if (trimmed.startsWith("[")) {
                JSONArray jsonArray = JSON.parseArray(trimmed);
                sanitizeJsonArray(jsonArray);
                return jsonArray.toJSONString();
            } else {
                // 非标准 JSON，按普通字符串处理
                return sanitize(trimmed);
            }
        } catch (Exception e) {
            // JSON 解析失败则不做 Body 级别 XSS 处理，避免影响正常请求
            return body;
        }
    }

    private void sanitizeJsonObject(JSONObject jsonObject) {
        if (jsonObject == null) {
            return;
        }
        Iterator<Map.Entry<String, Object>> iterator = jsonObject.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            Object value = entry.getValue();
            if (value instanceof String) {
                entry.setValue(sanitize((String) value));
            } else if (value instanceof JSONObject) {
                sanitizeJsonObject((JSONObject) value);
            } else if (value instanceof JSONArray) {
                sanitizeJsonArray((JSONArray) value);
            }
        }
    }

    private void sanitizeJsonArray(JSONArray jsonArray) {
        if (jsonArray == null) {
            return;
        }
        for (int i = 0; i < jsonArray.size(); i++) {
            Object value = jsonArray.get(i);
            if (value instanceof String) {
                jsonArray.set(i, sanitize((String) value));
            } else if (value instanceof JSONObject) {
                sanitizeJsonObject((JSONObject) value);
            } else if (value instanceof JSONArray) {
                sanitizeJsonArray((JSONArray) value);
            }
        }
    }

    private String sanitize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Jsoup.clean(value, SAFELIST);
    }
}