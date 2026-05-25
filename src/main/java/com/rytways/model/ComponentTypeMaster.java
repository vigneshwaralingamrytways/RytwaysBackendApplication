package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Data;

@Data
@Entity
public class ComponentTypeMaster {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)

	private long componentTypeId;

	private String componentType;
//	private String  componentName;
}
