package com.nayepankh.vims.client.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Generic wrapper for a Spring Data Page JSON response. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Page<T> {
    public List<T> content;
    public int number;        // current page index (0-based)
    public int size;
    public int totalPages;
    public long totalElements;
    public boolean first;
    public boolean last;
}
