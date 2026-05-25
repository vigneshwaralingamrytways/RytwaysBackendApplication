package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ExpenseCatagoryEntity;
@Repository
public interface ExpenseCatagoryRepo  extends JpaRepository<ExpenseCatagoryEntity,Long>{

}
