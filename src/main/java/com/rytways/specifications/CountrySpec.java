package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CountryNameMasterEntity;

public class CountrySpec {

    public static Specification<CountryNameMasterEntity> countryNameLike(String countryName) {
        return (root, query, builder) ->
                (countryName == null || countryName.isEmpty())
                        ? builder.conjunction()
                        : builder.like(builder.lower(root.get("countryName")),
                        "%" + countryName.toLowerCase() + "%");
    }
}
