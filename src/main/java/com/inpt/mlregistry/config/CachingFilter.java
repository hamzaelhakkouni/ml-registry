package com.inpt.mlregistry.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

/**
 * Combines multiple HTTP caching headers on GET /api/** responses:
 * Cache-Control, ETag (+ If-None-Match -> 304), Last-Modified (+ If-Modified-Since -> 304),
 * Expires, Vary, and Content-Language. Mutations invalidate Last-Modified and send Cache-Control: no-store.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class CachingFilter extends OncePerRequestFilter {

    private static final Pattern ITEM_PATH_PATTERN =
            Pattern.compile("^/api(?:/v[12])?/(?:models|users|evaluations)/[^/]+$");

    private final AtomicLong lastModifiedMillis =
            new AtomicLong((System.currentTimeMillis() / 1000L) * 1000L);

    private final LocaleResolver localeResolver;

    @Value("${app.cache.collection-max-age:60}")
    private long collectionMaxAgeSeconds;

    @Value("${app.cache.item-max-age:120}")
    private long itemMaxAgeSeconds;

    public CachingFilter(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path == null || !path.startsWith("/api");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String method = request.getMethod();

        // Mutations: disable caching and advance Last-Modified timestamp on success
        if ("POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)) {
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            filterChain.doFilter(request, response);
            if (response.getStatus() >= 200 && response.getStatus() < 300) {
                lastModifiedMillis.set((System.currentTimeMillis() / 1000L) * 1000L);
            }
            return;
        }

        if (!"GET".equalsIgnoreCase(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Resolve Content-Language header explicitly
        Locale locale = localeResolver.resolveLocale(request);
        String languageTag = (locale != null && "en".equalsIgnoreCase(locale.getLanguage())) ? "en" : "fr";
        response.setHeader(HttpHeaders.CONTENT_LANGUAGE, languageTag);

        // Ensure Vary accounts for representation, language, compression, and API version
        CompressionFilter.appendVary(response, HttpHeaders.ACCEPT);
        CompressionFilter.appendVary(response, HttpHeaders.ACCEPT_LANGUAGE);
        CompressionFilter.appendVary(response, HttpHeaders.ACCEPT_ENCODING);
        CompressionFilter.appendVary(response, "X-API-Version");

        String path = request.getRequestURI();
        long maxAge = ITEM_PATH_PATTERN.matcher(path).matches()
                ? itemMaxAgeSeconds
                : collectionMaxAgeSeconds;
        long currentLastMod = lastModifiedMillis.get();

        // Capture full response (including any compression applied by inner CompressionFilter)
        CompressionFilter.BufferedResponseWrapper wrapper = new CompressionFilter.BufferedResponseWrapper(response);
        filterChain.doFilter(request, wrapper);

        byte[] body = wrapper.getCapturedBytes();

        if (response.isCommitted()) {
            return;
        }

        if (wrapper.getStatus() != HttpServletResponse.SC_OK) {
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            response.setContentLength(body.length);
            response.getOutputStream().write(body);
            return;
        }

        // Compute strong ETag incorporating body bytes, Content-Type, Content-Encoding, Content-Language
        String etag = computeEtag(
                body,
                response.getContentType(),
                response.getHeader(HttpHeaders.CONTENT_ENCODING),
                languageTag
        );

        String cacheControl = "public, max-age=" + maxAge + ", must-revalidate";
        Instant expiresInstant = Instant.now().plusSeconds(maxAge);
        String expiresHeader = DateTimeFormatter.RFC_1123_DATE_TIME
                .withZone(ZoneOffset.UTC)
                .format(expiresInstant);

        response.setHeader(HttpHeaders.CACHE_CONTROL, cacheControl);
        response.setHeader(HttpHeaders.ETAG, etag);
        response.setDateHeader(HttpHeaders.LAST_MODIFIED, currentLastMod);
        response.setHeader(HttpHeaders.EXPIRES, expiresHeader);

        // Conditional request check: If-None-Match (takes precedence over If-Modified-Since per RFC 9110)
        String ifNoneMatch = request.getHeader(HttpHeaders.IF_NONE_MATCH);
        if (ifNoneMatch != null && etagMatches(ifNoneMatch, etag)) {
            response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
            response.setContentLength(0);
            return;
        }

        // Conditional request check: If-Modified-Since
        long ifModifiedSince = request.getDateHeader(HttpHeaders.IF_MODIFIED_SINCE);
        if (ifNoneMatch == null && ifModifiedSince != -1 && ifModifiedSince >= currentLastMod) {
            response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
            response.setContentLength(0);
            return;
        }

        response.setContentLength(body.length);
        response.getOutputStream().write(body);
    }

    private String computeEtag(byte[] body, String contentType, String encoding, String language) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            if (contentType != null) {
                md.update(contentType.getBytes(StandardCharsets.UTF_8));
            }
            if (encoding != null) {
                md.update(encoding.getBytes(StandardCharsets.UTF_8));
            }
            if (language != null) {
                md.update(language.getBytes(StandardCharsets.UTF_8));
            }
            md.update(body);
            byte[] digest = md.digest();
            return "\"" + HexFormat.of().formatHex(digest, 0, 16) + "\"";
        } catch (NoSuchAlgorithmException e) {
            return "\"" + Integer.toHexString(body.length) + "\"";
        }
    }

    private boolean etagMatches(String ifNoneMatchHeader, String currentEtag) {
        for (String candidate : ifNoneMatchHeader.split(",")) {
            String trimmed = candidate.trim();
            if ("*".equals(trimmed) || trimmed.equals(currentEtag)) {
                return true;
            }
            if (trimmed.startsWith("W/") && trimmed.substring(2).equals(currentEtag)) {
                return true;
            }
        }
        return false;
    }
}
