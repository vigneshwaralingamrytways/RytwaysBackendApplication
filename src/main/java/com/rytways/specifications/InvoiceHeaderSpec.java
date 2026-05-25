package com.rytways.specifications;

import java.time.LocalDate;

import javax.persistence.criteria.Join;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.StatusMaster;

public class InvoiceHeaderSpec {

	public static Specification<InvoiceHeaderEntity> excludeCanceledInvoices() {
		return (root, query, builder) -> {
			Join<InvoiceHeaderEntity, StatusMaster> statusJoin = root.join("status");
			return builder.notEqual(builder.lower(statusJoin.get("statusName")), "cancel");
		};
	}

	public static Specification<InvoiceHeaderEntity> customerIdEquals(Long customerId) {
		return (root, query, builder) -> (customerId == null || customerId <= 0) ? builder.conjunction()
				: builder.equal(root.get("customerId"), customerId);
	}

	public static Specification<InvoiceHeaderEntity> invoiceDateFrom(LocalDate fromDate) {
		return (root, query, builder) -> (fromDate == null) ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("invoiceDate"), fromDate);
	}

	public static Specification<InvoiceHeaderEntity> invoiceDateTo(LocalDate toDate) {
		return (root, query, builder) -> (toDate == null) ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("invoiceDate"), toDate);
	}

	public static Specification<InvoiceHeaderEntity> invoiceTypeOfHeaderLike(String type) {
		return (root, query, builder) -> (type == null || type.isEmpty()) ? builder.conjunction()
				: builder.equal(root.get("typeOfInvoiceHeader"), type);
	}
}
