package com.rytways.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.CommentSearchDTO;
import com.rytways.model.ActivityMaster;
import com.rytways.model.IssueSolution;
import com.rytways.model.IssueSolutionComments;
import com.rytways.repository.ActivityMasterRepo;
import com.rytways.repository.IssueSolutionCommentsRepo;
import com.rytways.repository.IssueSolutionRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.IssueCommentsSpec;

@Component
@Service
@Transactional
public class IssueSolutionService {

	@Autowired
	private ActivityMasterRepo activityMasterRepo;

	@Autowired
	private IssueSolutionRepo issueSolutionRepo;

	@Autowired
	private IssueSolutionCommentsRepo issueSolutionCommmentsRepo;

	public IssueSolution createIssueSolution(IssueSolution doc) {
		// TODO Auto-generated method stub
		return issueSolutionRepo.save(doc);
	}

	public IssueSolution loadDetails(IssueSolution doc) {
		// TODO Auto-generated method stub
		return issueSolutionRepo.findByIssueTypeAndFunctionActivityId(doc.getIssueType(), doc.getFunctionActivityId());
	}

	public IssueSolutionComments createIssueSolutionComments(IssueSolutionComments doc) {
		// TODO Auto-generated method stub
		Optional<IssueSolutionComments> issueSol = issueSolutionCommmentsRepo.findById(doc.getCommentId());
		if (!issueSol.isPresent()) {
			String userName = SecurityUtils.getCurrentUser().getUsername();
			doc.setUpdateBy(userName);
		}
		return issueSolutionCommmentsRepo.save(doc);
	}

	public List<IssueSolutionComments> getAllIssueSolutionComments(IssueSolutionComments com) {
		List<IssueSolutionComments> list = issueSolutionCommmentsRepo.findByIssueId(com.getIssueId());
		return list;
	}

//	public IssueSolution loadDetailsWithComments(IssueSolution doc) {
//    IssueSolution issue = issueSolutionRepo.findByIssueTypeAndFunctionActivityId(
//        doc.getIssueType(), doc.getFunctionActivityId()
//    );
//
//    if (issue != null) {
//        List<IssueSolutionComments> comments = issueSolutionCommmentsRepo.findByIssueId(issue.getIssueId());
//        issue.setCommentList(comments);
//    }
//
//    return issue;
//}

	public IssueSolution loadDetailsWithComments(IssueSolution doc) {
		// Try to find existing issue based on type and activity
		IssueSolution issue = issueSolutionRepo.findByIssueTypeAndFunctionActivityId(doc.getIssueType(),
				doc.getFunctionActivityId());
		List<IssueSolutionComments> comments = null;
		// If issue exists ? load comments
		if (issue != null) {
			comments = issueSolutionCommmentsRepo.findByIssueId(issue.getIssueId());
			issue.setCommentList(comments);
			return issue;
		}

		// If not exists ? create new record
		IssueSolution newIssue = new IssueSolution();
		newIssue.setIssueType(doc.getIssueType());
		newIssue.setFunctionActivityId(doc.getFunctionActivityId());
//	    newIssue.setReleaseTrackId(doc.getReleaseTrackId());
		newIssue.setIssueStatus("Created");

//	    newIssue.setCreatedBy(doc.getCreatedBy());
		newIssue = issueSolutionRepo.save(newIssue);

		// initialize empty comments
		newIssue.setCommentList(Collections.singletonList(null));
		return newIssue;
	}

	public IssueSolution loadDetailsWithActComments(IssueSolution doc) {

		// Null or empty checks for all 4 fields
		if (doc.getIssueType() != null && !doc.getIssueType().trim().isEmpty() && doc.getFunctionActivityId() != null
				&& doc.getReleaseTrackId() != null) { // Replace with your actual 4th field

			IssueSolution issue = issueSolutionRepo.findByIssueTypeAndFunctionActivityIdAndReleaseTrackId(
					doc.getIssueType(), doc.getFunctionActivityId(), doc.getReleaseTrackId());

			if (issue != null) {
				List<IssueSolutionComments> comments = issueSolutionCommmentsRepo.findByIssueId(issue.getIssueId());
				issue.setCommentList(comments);
			}

			return issue;
		}

		// Return null or empty object if not all 4 params are present
		return null;
	}

	public List<Map<String, Object>> getCommentsDashboardData() {

		List<IssueSolutionComments> commentsList = issueSolutionCommmentsRepo.findAll();
		List<Map<String, Object>> resultList = new ArrayList<>();
		for (IssueSolutionComments comment : commentsList) {
			Map<String, Object> map = new HashMap<>();
			IssueSolution issue = null;

			if (comment != null && comment.getIssueId() != null) {
				issue = issueSolutionRepo.findById(comment.getIssueId()).orElse(null);
			}
			String processName = "N/A";
			String functionName = "N/A";
			String activityName = "N/A";
			if (issue != null) {
				ActivityMaster act = activityMasterRepo.findById(issue.getFunctionActivityId()).get();
				activityName = act.getActivityName();
				functionName = act.getFunction().getFunctionName();
				processName = act.getFunction().getProcess().getProcessName();
			}
			map.put("processName", processName);
			map.put("functionName", functionName);
			map.put("activityName", activityName);
			String cType = comment.getCommentType();
			map.put("source", comment.getSource() != null ? comment.getSource() : "");
			map.put("commentType", cType != null ? cType : "N/A");

			String issueComments = comment.getIssueComments() != null ? comment.getIssueComments() : "N/A";
			String commentNotes = comment.getCommentNotes() != null ? comment.getCommentNotes() : "N/A";

			map.put("issueComments",
					issueComments.length() > 1024 ? issueComments.substring(0, 1021) + "..." : issueComments);
			map.put("commentNotes",
					commentNotes.length() > 1024 ? commentNotes.substring(0, 1021) + "..." : commentNotes);

			map.put("updateBy", comment.getUpdateBy() != null ? comment.getUpdateBy() : "N/A");
			map.put("updateOn", comment.getUpdateOn());
			map.put("responseBy", comment.getResponseBy() != null ? comment.getResponseBy() : "N/A");
			map.put("responseOn", comment.getResponseOn());
			map.put("commentStatus", comment.getCommentStatus() != null ? comment.getCommentStatus() : "N/A");
			map.put("commentId", comment.getCommentId());
			map.put("issueId", comment.getIssueId());

			resultList.add(map);
		}
		return resultList;
	}

	public List<IssueSolutionComments> searchComments(CommentSearchDTO data) {
		LocalDate from = (data.getFromDate() != null && !data.getFromDate().isEmpty())
				? LocalDate.parse(data.getFromDate())
				: null;
		LocalDate to = (data.getToDate() != null && !data.getToDate().isEmpty())
				? LocalDate.parse(data.getToDate())
				: null;

		Specification<IssueSolutionComments> spec = Specification
				.where(IssueCommentsSpec.issueResponseLike(data.getCommentNotes()))
				.and(IssueCommentsSpec.commentTypeEquals(data.getCommentType()))
				.and(IssueCommentsSpec.issueCommentsLike(data.getIssueComments()))
				.and(IssueCommentsSpec.updateDateFrom(from)).and(IssueCommentsSpec.updateDateTo(to));

		return issueSolutionCommmentsRepo.findAll(spec);
	}

}
