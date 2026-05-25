package com.rytways.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DocumentEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long documentId;
	private String documentType;
	private String documentTitle;
//	@OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
////	@JsonIgnore
//	@JsonManagedReference
//	private List<DocumentParagraphEntity> paragraphs;

//	@Column(name = "feild_id")
//	private Long feildId;

	@OneToMany(mappedBy = "documentEntity", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	@JoinColumn(name = "feild_id", insertable = false, updatable = false)
//	@JsonManagedReference
	private List<DocumentFeildsEntity> documentsFeilds;
	private Boolean isPdfGenerated;
	private String pdfPath;
//	private LocalDate date;

}
