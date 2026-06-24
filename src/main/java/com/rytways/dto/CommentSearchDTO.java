package com.rytways.dto;

import javax.persistence.Entity;

import lombok.Data;

@Data

public class CommentSearchDTO {

	private String activityName;
	private String commentType;
	private String issueComments;
	private String commentNotes;
	private String fromDate;
	private String toDate;
}
