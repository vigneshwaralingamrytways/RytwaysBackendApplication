package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.IssueSolution;
import com.rytways.model.IssueSolutionComments;

public class IssueCommentsSpec {

	public static Specification<IssueSolutionComments> commentTypeEquals(String commentType) {
		return (root, query, builder) -> (commentType == null || commentType.isEmpty()) ? builder.conjunction()
				: builder.equal(root.get("commentType"), commentType);
	}

	public static Specification<IssueSolutionComments> issueCommentsLike(String issueComments) {
		return (root, query, builder) -> (issueComments == null || issueComments.isEmpty()) ? builder.conjunction()
				: builder.like(builder.lower(root.get("issueComments")), "%" + issueComments.toLowerCase() + "%");
	}

	public static Specification<IssueSolutionComments> issueResponseLike(String reposne) {
		return (root, query, builder) -> (reposne == null || reposne.isEmpty()) ? builder.conjunction()
				: builder.like(builder.lower(root.get("commentNotes")), "%" + reposne.toLowerCase() + "%");
	}

	public static Specification<IssueSolutionComments> updateDateFrom(LocalDate fromDate) {
		return (root, query, builder) -> (fromDate == null) ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("updateOn"), fromDate);
	}

	public static Specification<IssueSolutionComments> updateDateTo(LocalDate toDate) {
		return (root, query, builder) -> (toDate == null) ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("updateOn"), toDate);
	}
}