package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;
import com.rytways.model.EmployeeRole;

public class EmployeeRoleSpec {

    public static Specification<EmployeeRole> roleNameLike(String roleName) {
        return (root, query, builder) ->
                (roleName == null || roleName.trim().isEmpty())
                        ? builder.conjunction()
                        : builder.like(builder.lower(root.get("empRoleName")),
                                "%" + roleName.toLowerCase() + "%");
    }

   

  
}