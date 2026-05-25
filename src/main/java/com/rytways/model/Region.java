package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Region extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private String regionName;

	private String groupName;

	@Column(name = "state_id")
	private Long stateId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "state_id", nullable = false, insertable = false, updatable = false)
	private StateMasterEntity state;

	@Column(name = "country_id")
	private Long countryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "country_id", nullable = false, insertable = false, updatable = false)
	private CountryNameMasterEntity country;

	/*
	 * @OneToMany(mappedBy = "regions",fetch =
	 * FetchType.EAGER,cascade=CascadeType.ALL)
	 * 
	 * @JsonManagedReference private List<DiscountMaster> discounts;
	 */

}
