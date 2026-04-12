package com.novel.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.novel.utils.XssUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
@Order(1)
public class XssFilter implements Filter {

    private static final Set<String> SKIP_HEADERS = Set.of(
            "authorization", "content-type", "accept", "cache-control"
    );

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        String contentType = httpRequest.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            chain.doFilter(new XssJsonRequestWrapper(httpRequest, objectMapper), response);
        } else {
            chain.doFilter(new XssFormRequestWrapper(httpRequest), response);
        }
    }

    private static class XssFormRequestWrapper extends HttpServletRequestWrapper {

        public XssFormRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return XssUtil.stripXss(value);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] cleaned = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                cleaned[i] = XssUtil.stripXss(values[i]);
            }
            return cleaned;
        }

        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            if (name != null && SKIP_HEADERS.contains(name.toLowerCase())) {
                return value;
            }
            return XssUtil.stripXss(value);
        }
    }

    private static class XssJsonRequestWrapper extends HttpServletRequestWrapper {

        private final byte[] body;

        public XssJsonRequestWrapper(HttpServletRequest request, ObjectMapper objectMapper) throws IOException {
            super(request);
            String requestBody = readBody(request);
            byte[] tempBody;
            if (StringUtils.hasText(requestBody)) {
                try {
                    JsonNode rootNode = objectMapper.readTree(requestBody);
                    JsonNode cleanedNode = cleanJsonNode(rootNode);
                    tempBody = objectMapper.writeValueAsBytes(cleanedNode);
                } catch (Exception e) {
                    tempBody = requestBody.getBytes(StandardCharsets.UTF_8);
                }
            } else {
                tempBody = new byte[0];
            }
            body = tempBody;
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

        private JsonNode cleanJsonNode(JsonNode node) {
            if (node.isObject()) {
                ObjectNode objectNode = (ObjectNode) node;
                Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> field = fields.next();
                    JsonNode cleanedValue = cleanJsonNode(field.getValue());
                    objectNode.set(field.getKey(), cleanedValue);
                }
                return objectNode;
            } else if (node.isArray()) {
                ArrayNode arrayNode = (ArrayNode) node;
                for (int i = 0; i < arrayNode.size(); i++) {
                    arrayNode.set(i, cleanJsonNode(arrayNode.get(i)));
                }
                return arrayNode;
            } else if (node.isTextual()) {
                String cleaned = XssUtil.stripXss(node.asText());
                return TextNode.valueOf(cleaned);
            }
            return node;
        }

        @Override
        public ServletInputStream getInputStream() {
            final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body);
            return new ServletInputStream() {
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
                    throw new UnsupportedOperationException();
                }

                @Override
                public int read() {
                    return byteArrayInputStream.read();
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }

        @Override
        public int getContentLength() {
            return body.length;
        }

        @Override
        public long getContentLengthLong() {
            return body.length;
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return XssUtil.stripXss(value);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] cleaned = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                cleaned[i] = XssUtil.stripXss(values[i]);
            }
            return cleaned;
        }

        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            if (name != null && SKIP_HEADERS.contains(name.toLowerCase())) {
                return value;
            }
            return XssUtil.stripXss(value);
        }
    }
}
