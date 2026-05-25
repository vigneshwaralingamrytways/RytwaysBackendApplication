package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CurrencyMasterEntity;

public class CurrencySpec {

    public static Specification<CurrencyMasterEntity> currencyNameLike(String currencyName) {
        return (root, query, builder) ->
                (currencyName == null || currencyName.trim().isEmpty())
                        ? builder.conjunction()
                        : builder.like(builder.lower(root.get("currencyName")),
                        "%" + currencyName.toLowerCase() + "%");
    }

    public static Specification<CurrencyMasterEntity> currencySymbolLike(String currencySymbol) {
        return (root, query, builder) ->
                (currencySymbol == null || currencySymbol.trim().isEmpty())
                        ? builder.conjunction()
                        : builder.like(builder.lower(root.get("currencySymbol")),
                        "%" + currencySymbol.toLowerCase() + "%");
    }
}
