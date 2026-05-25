package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceTypeEntity {

	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	long serviceTypeId;
	String serviceTypeName;
	
}
