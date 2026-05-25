package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.TermsAndConditions;

@Repository
public interface TermsAndConditionsRepo extends JpaRepository<TermsAndConditions, Long> {

}
