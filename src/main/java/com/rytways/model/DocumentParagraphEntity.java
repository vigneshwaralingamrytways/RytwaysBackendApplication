package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DocumentParagraphEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long paragraphId;

	@Lob
	@Column(columnDefinition = "LONGTEXT")
	private String paragraphText;
	
 
	@Column(name = "document_id")
	private Long documentId;

	@ManyToOne(fetch = FetchType.LAZY)
//	@JsonBackReference
	@JsonIgnore
//	@JsonIgnoreProperties("documentsFeilds")
	@JoinColumn(name = "document_id", nullable = false, insertable = false, updatable = false)

	private DocumentEntity documentEntity;
}
