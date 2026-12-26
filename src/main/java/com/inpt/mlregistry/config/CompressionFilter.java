package com.inpt.mlregistry.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Compresses GET /api/** responses using either gzip or deflate,
 * respecting client preferences and quality factors (q) in Accept-Encoding.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class CompressionFilter extends OncePerRequestFilter {

    private static final List<String> SUPPORTED_ENCODINGS = List.of("gzip", "deflate", "identity");

    @Value("${app.compression.min-size:128}")
    private int minSizeBytes;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !"GET".equalsIgnoreCase(request.getMethod())
                || path == null
                || !path.startsWith("/api");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String acceptEncoding = request.getHeader(HttpHeaders.ACCEPT_ENCODING);
        String chosenEncoding = negotiateEncoding(acceptEncoding);

        appendVary(response, HttpHeaders.ACCEPT_ENCODING);

        if ("identity".equals(chosenEncoding)) {
            filterChain.doFilter(request, response);
            return;
        }

        BufferedResponseWrapper wrapper = new BufferedResponseWrapper(response);
        filterChain.doFilter(request, wrapper);

        byte[] rawBytes = wrapper.getCapturedBytes();

        if (response.isCommitted()) {
            return;
        }

        // Only compress 200 OK responses above the minimum size without existing Content-Encoding
        if (wrapper.getStatus() != HttpServletResponse.SC_OK
                || rawBytes.length < minSizeBytes
                || response.getHeader(HttpHeaders.CONTENT_ENCODING) != null) {
            response.setContentLength(rawBytes.length);
            response.getOutputStream().write(rawBytes);
            return;
        }

        byte[] compressed = switch (chosenEncoding) {
            case "gzip" -> gzipCompress(rawBytes);
            case "deflate" -> deflateCompress(rawBytes);
            default -> rawBytes;
        };

        response.setHeader(HttpHeaders.CONTENT_ENCODING, chosenEncoding);
        response.setContentLength(compressed.length);
        response.getOutputStream().write(compressed);
    }

    /**
     * Parses Accept-Encoding with RFC 9110 quality coefficients (e.g. "gzip;q=0.5, deflate;q=0.9").
     */
    static String negotiateEncoding(String acceptEncodingHeader) {
        if (acceptEncodingHeader == null || acceptEncodingHeader.isBlank()) {
            return "identity";
        }

        Map<String, Double> weights = new HashMap<>();
        for (String part : acceptEncodingHeader.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] segments = trimmed.split(";");
            String coding = segments[0].trim().toLowerCase(Locale.ROOT);
            double q = 1.0;

            for (int i = 1; i < segments.length; i++) {
                String param = segments[i].trim().toLowerCase(Locale.ROOT);
                if (param.startsWith("q=")) {
                    try {
                        q = Double.parseDouble(param.substring(2).trim());
                        q = Math.max(0.0, Math.min(1.0, q));
                    } catch (NumberFormatException ignored) {
                        q = 0.0;
                    }
                }
            }

            weights.merge(coding, q, Math::max);
        }

        Double wildcardQ = weights.get("*");
        String bestEncoding = "identity";
        double bestQ = 0.0;

        for (String candidate : SUPPORTED_ENCODINGS) {
            double q;
            if (weights.containsKey(candidate)) {
                q = weights.get(candidate);
            } else if (wildcardQ != null) {
                q = wildcardQ;
            } else {
                q = 0.0;
            }

            if (q > bestQ) {
                bestQ = q;
                bestEncoding = candidate;
            }
        }

        return bestEncoding;
    }

    private byte[] gzipCompress(byte[] input) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(input);
        }
        return out.toByteArray();
    }

    private byte[] deflateCompress(byte[] input) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (DeflaterOutputStream deflate = new DeflaterOutputStream(out)) {
            deflate.write(input);
        }
        return out.toByteArray();
    }

    static void appendVary(HttpServletResponse response, String headerName) {
        Collection<String> existing = response.getHeaders(HttpHeaders.VARY);
        for (String value : existing) {
            for (String token : value.split(",")) {
                if (token.trim().equalsIgnoreCase(headerName)) {
                    return;
                }
            }
        }
        response.addHeader(HttpHeaders.VARY, headerName);
    }

    static class BufferedResponseWrapper extends HttpServletResponseWrapper {

        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        private ServletOutputStream outputStream;
        private PrintWriter writer;

        BufferedResponseWrapper(HttpServletResponse response) {
            super(response);
        }

        @Override
        public ServletOutputStream getOutputStream() {
            if (writer != null) {
                throw new IllegalStateException("getWriter() has already been called");
            }
            if (outputStream == null) {
                outputStream = new ServletOutputStream() {
                    @Override
                    public boolean isReady() {
                        return true;
                    }

                    @Override
                    public void setWriteListener(WriteListener listener) {
                    }

                    @Override
                    public void write(int b) {
                        buffer.write(b);
                    }
                };
            }
            return outputStream;
        }

        @Override
        public PrintWriter getWriter() {
            if (outputStream != null) {
                throw new IllegalStateException("getOutputStream() has already been called");
            }
            if (writer == null) {
                String encoding = getCharacterEncoding() != null ? getCharacterEncoding() : StandardCharsets.UTF_8.name();
                writer = new PrintWriter(new OutputStreamWriter(buffer, java.nio.charset.Charset.forName(encoding)));
            }
            return writer;
        }

        @Override
        public void flushBuffer() throws IOException {
            if (writer != null) {
                writer.flush();
            } else if (outputStream != null) {
                outputStream.flush();
            }
        }

        byte[] getCapturedBytes() throws IOException {
            flushBuffer();
            return buffer.toByteArray();
        }
    }
}
