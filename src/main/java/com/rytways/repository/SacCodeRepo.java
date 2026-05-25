package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SacCodeEntity;

@Repository
public interface SacCodeRepo extends JpaRepository<SacCodeEntity, Long> {
}