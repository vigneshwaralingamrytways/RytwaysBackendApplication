package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class SacCodeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)

	private Long sacCodeId;

	private String sacCode;
	private String description;
}
