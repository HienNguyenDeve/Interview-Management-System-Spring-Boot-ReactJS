package com.hiennguyen.ims.response;

import java.util.Collection;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.PagedModel;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CustomResponseData<T> {
    private Collection<T> data;

    private PagedModel.PageMetadata page;

    private Links links;
}
