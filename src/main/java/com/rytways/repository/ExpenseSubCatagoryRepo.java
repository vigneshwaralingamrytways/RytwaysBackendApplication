package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ExpenseSubCatagoryEntity;
@Repository
public interface ExpenseSubCatagoryRepo  extends JpaRepository<ExpenseSubCatagoryEntity,Long>{

}
