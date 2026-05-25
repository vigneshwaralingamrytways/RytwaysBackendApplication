
package com.rytways.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.rytways.model.ManageExpenseEntity;

public interface ManageExpenseRepo extends JpaRepository<ManageExpenseEntity, Long> {

	@Query("SELECT SUM(e.amount) FROM ManageExpenseEntity e")
	BigDecimal getTotalExpenseAmount();
}
