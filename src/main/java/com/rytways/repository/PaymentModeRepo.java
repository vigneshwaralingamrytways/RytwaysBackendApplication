package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.PaymentModeEntity;

@Repository
public interface PaymentModeRepo extends JpaRepository<PaymentModeEntity,Long>{

}
