package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class IssueSolutionComments extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private long commentId;

	private String commentType;

	private String issueComments;

	private String commentStatus;

	@Lob
	private String commentNotes;

	private Long issueId;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updateBy", referencedColumnName = "UserId", insertable = false, updatable = false)
    private Users updatedByUser;
	private Long updateBy;

	private LocalDate updateOn = LocalDate.now();
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responseBy", referencedColumnName = "UserId", insertable = false, updatable = false)
    private Users respondedByUser;
	private Long responseBy;

	private LocalDate responseOn;

	private String source;

}