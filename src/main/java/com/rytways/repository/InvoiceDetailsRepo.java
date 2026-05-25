package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceDetailsEntity;

@Repository
public interface InvoiceDetailsRepo extends JpaRepository<InvoiceDetailsEntity, Long> {

//	List<InvoiceDetailsEntity> findByInvoiceHeaderId(Long id);
	List<InvoiceDetailsEntity> findByInvoiceHeader_InvoiceHeaderId(Long invoiceHeaderId);

	@Query("SELECT SUM(i.buyingPrice) FROM InvoiceDetailsEntity i WHERE i.invoiceHeaderId = :headerId")
	BigDecimal getTotalBuyingPriceByHeaderId(@Param("headerId") Long headerId);

	@Query("SELECT SUM(i.marginAmount) FROM InvoiceDetailsEntity i WHERE i.invoiceHeaderId = :headerId")
	BigDecimal getTotalMarginAmountByHeaderId(@Param("headerId") Long headerId);

}
