package com.inpt.mlregistry.config;

import org.springframework.data.domain.Page;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.function.Function;

/**
 * Shared helper for building Richardson Level 3 HATEOAS PagedModel responses
 * with self/first/prev/next/last pagination links preserving active query parameters.
 */
public final class HateoasUtils {

    private HateoasUtils() {
    }

    public static String baseUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
    }

    public static String apiPrefix(String version) {
        return "v2".equals(version) ? "/api/v2" : ("v1".equals(version) ? "/api/v1" : "/api");
    }

    public static <T> PagedModel<EntityModel<T>> toPagedModel(Page<T> page,
                                                              Function<T, EntityModel<T>> itemMapper) {
        List<EntityModel<T>> items = page.getContent().stream().map(itemMapper).toList();
        PagedModel.PageMetadata metadata = new PagedModel.PageMetadata(
                page.getSize(),
                page.getNumber(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        PagedModel<EntityModel<T>> model = PagedModel.of(items, metadata);

        model.add(pageLink(page.getNumber(), page.getSize(), "self"));
        model.add(pageLink(0, page.getSize(), "first"));
        if (page.hasPrevious()) {
            model.add(pageLink(page.getNumber() - 1, page.getSize(), "prev"));
        }
        if (page.hasNext()) {
            model.add(pageLink(page.getNumber() + 1, page.getSize(), "next"));
        }
        int lastPage = Math.max(0, page.getTotalPages() - 1);
        model.add(pageLink(lastPage, page.getSize(), "last"));

        return model;
    }

    private static Link pageLink(int page, int size, String rel) {
        UriComponentsBuilder builder = ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", page)
                .replaceQueryParam("size", size);
        return Link.of(builder.build().encode().toUriString(), rel);
    }

    public static Link typedLink(String href, String rel, String method) {
        return Link.of(href, rel).withType(method);
    }
}
