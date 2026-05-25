package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.StateMasterEntity;

public class StateSpec {

    public static Specification<StateMasterEntity> stateNameLike(String stateName) {
        return (root, query, builder) ->
                (stateName == null || stateName.trim().isEmpty())
                        ? builder.conjunction()
                        : builder.like(builder.lower(root.get("stateName")),
                        "%" + stateName.toLowerCase() + "%");
    }
}
