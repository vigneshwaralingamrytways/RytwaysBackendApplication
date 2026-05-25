package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.StatusMaster;

public class StatusSpec {

	

	    public static Specification<StatusMaster> statusNameLike(String statusName) {
	        return (root, query, builder) ->
	                (statusName == null || statusName.trim().isEmpty())
	                        ? builder.conjunction()
	                        : builder.like(builder.lower(root.get("statusName")),
	                        "%" + statusName.toLowerCase() + "%");
	    }
	

}
