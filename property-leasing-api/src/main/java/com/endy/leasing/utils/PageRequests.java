package com.endy.leasing.utils;

import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Builds a safe PageRequest from query parameters: size is capped, sort fields are whitelisted. */
public final class PageRequests {

    public static final int MAX_SIZE = 100;

    private PageRequests() {}

    /** @param sort "field" or "field,asc|desc"; anything not in {@code allowed} falls back to {@code defaultSort}. */
    public static PageRequest of(int page, int size, String sort, Set<String> allowed, Sort defaultSort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return PageRequest.of(safePage, safeSize, parse(sort, allowed, defaultSort));
    }

    private static Sort parse(String sort, Set<String> allowed, Sort defaultSort) {
        if (sort == null || sort.isBlank()) {
            return defaultSort;
        }
        String[] parts = sort.split(",");
        String field = parts[0].trim();
        if (!allowed.contains(field)) {
            return defaultSort;
        }
        boolean desc = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim());
        return Sort.by(desc ? Sort.Direction.DESC : Sort.Direction.ASC, field).and(Sort.by("id"));
    }
}
