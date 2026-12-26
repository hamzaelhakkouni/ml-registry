package com.inpt.mlregistry.config;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Custom HttpMessageConverter serializing API responses (EntityModel, PagedModel,
 * CollectionModel, Page, Collection, Map, or POJO DTOs/entities) to RFC-4180 CSV.
 */
public class CsvHttpMessageConverter extends AbstractHttpMessageConverter<Object> {

    public CsvHttpMessageConverter() {
        super(new MediaType("text", "csv", StandardCharsets.UTF_8));
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        if (clazz == String.class || clazz == byte[].class || Resource.class.isAssignableFrom(clazz)) {
            return false;
        }
        return true;
    }

    @Override
    protected boolean canRead(MediaType mediaType) {
        return false;
    }

    @Override
    protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage)
            throws IOException, HttpMessageNotReadableException {
        throw new UnsupportedOperationException("CSV deserialization is not supported");
    }

    @Override
    protected void writeInternal(Object body, HttpOutputMessage outputMessage)
            throws IOException, HttpMessageNotWritableException {
        outputMessage.getHeaders().setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));

        List<Map<String, String>> rows = extractRows(body);

        // Preserve insertion order of all headers encountered across rows
        Set<String> headers = new LinkedHashSet<>();
        for (Map<String, String> row : rows) {
            headers.addAll(row.keySet());
        }

        OutputStreamWriter writer = new OutputStreamWriter(outputMessage.getBody(), StandardCharsets.UTF_8);
        if (!headers.isEmpty()) {
            writeRow(writer, headers);
            for (Map<String, String> row : rows) {
                List<String> values = new ArrayList<>(headers.size());
                for (String header : headers) {
                    values.add(row.getOrDefault(header, ""));
                }
                writeRow(writer, values);
            }
        }
        writer.flush();
    }

    private List<Map<String, String>> extractRows(Object body) {
        List<Map<String, String>> rows = new ArrayList<>();
        if (body == null) {
            return rows;
        }
        if (body instanceof PagedModel<?> pagedModel) {
            for (Object item : pagedModel.getContent()) {
                rows.add(flattenItem(item));
            }
            return rows;
        }
        if (body instanceof CollectionModel<?> collectionModel) {
            for (Object item : collectionModel.getContent()) {
                rows.add(flattenItem(item));
            }
            return rows;
        }
        if (body instanceof Page<?> page) {
            for (Object item : page.getContent()) {
                rows.add(flattenItem(item));
            }
            return rows;
        }
        if (body instanceof Collection<?> collection) {
            for (Object item : collection) {
                rows.add(flattenItem(item));
            }
            return rows;
        }
        rows.add(flattenItem(body));
        return rows;
    }

    private Map<String, String> flattenItem(Object item) {
        Map<String, String> flat = new LinkedHashMap<>();
        if (item == null) {
            return flat;
        }
        if (item instanceof EntityModel<?> entityModel) {
            flattenObject(entityModel.getContent(), "", flat, 0);
            for (Link link : entityModel.getLinks()) {
                flat.put("link." + link.getRel().value(), link.getHref());
            }
            return flat;
        }
        if (item instanceof Map<?, ?> map) {
            flattenMap(map, "", flat, 0);
            return flat;
        }
        flattenObject(item, "", flat, 0);
        return flat;
    }

    private void flattenMap(Map<?, ?> map, String prefix, Map<String, String> out, int depth) {
        if (depth > 3) {
            return;
        }
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = prefix.isEmpty() ? String.valueOf(entry.getKey()) : prefix + "." + entry.getKey();
            flattenValue(entry.getValue(), key, out, depth + 1);
        }
    }

    private void flattenObject(Object obj, String prefix, Map<String, String> out, int depth) {
        if (obj == null || depth > 3) {
            return;
        }
        if (isSimpleValue(obj)) {
            out.put(prefix.isEmpty() ? "value" : prefix, formatSimple(obj));
            return;
        }
        if (obj instanceof Map<?, ?> map) {
            flattenMap(map, prefix, out, depth);
            return;
        }
        try {
            BeanInfo info = Introspector.getBeanInfo(obj.getClass(), Object.class);
            for (PropertyDescriptor pd : info.getPropertyDescriptors()) {
                Method getter = pd.getReadMethod();
                if (getter == null || "class".equals(pd.getName()) || "links".equals(pd.getName())) {
                    continue;
                }
                Object value = getter.invoke(obj);
                String key = prefix.isEmpty() ? pd.getName() : prefix + "." + pd.getName();
                flattenValue(value, key, out, depth + 1);
            }
        } catch (Exception e) {
            out.put(prefix.isEmpty() ? "value" : prefix, String.valueOf(obj));
        }
    }

    private void flattenValue(Object value, String key, Map<String, String> out, int depth) {
        if (value == null) {
            out.put(key, "");
        } else if (isSimpleValue(value)) {
            out.put(key, formatSimple(value));
        } else if (value instanceof Collection<?> col) {
            List<String> parts = new ArrayList<>();
            for (Object element : col) {
                if (element instanceof Link link) {
                    out.put(key + "." + link.getRel().value(), link.getHref());
                } else {
                    parts.add(formatSimple(element));
                }
            }
            if (!parts.isEmpty()) {
                out.put(key, String.join("|", parts));
            }
        } else if (value instanceof Map<?, ?> map) {
            flattenMap(map, key, out, depth);
        } else if (depth <= 2) {
            flattenObject(value, key, out, depth);
        } else {
            out.put(key, String.valueOf(value));
        }
    }

    private boolean isSimpleValue(Object value) {
        return value instanceof CharSequence
                || value instanceof Number
                || value instanceof Boolean
                || value instanceof Enum<?>
                || value instanceof LocalDate
                || value instanceof LocalDateTime
                || value instanceof UUID;
    }

    private String formatSimple(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof LocalDate ld) {
            return LocaleDateFormatter.formatDate(ld);
        }
        if (value instanceof LocalDateTime ldt) {
            return LocaleDateFormatter.formatDateTime(ldt);
        }
        return String.valueOf(value);
    }

    private void writeRow(OutputStreamWriter writer, Collection<String> fields) throws IOException {
        boolean first = true;
        for (String field : fields) {
            if (!first) {
                writer.write(',');
            }
            writer.write(escapeCsv(field));
            first = false;
        }
        writer.write("\r\n");
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean mustQuote = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (mustQuote) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
