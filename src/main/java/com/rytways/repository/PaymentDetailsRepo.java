package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.PaymentDetailsEntity;

@Repository
public interface PaymentDetailsRepo extends JpaRepository<PaymentDetailsEntity, Long> {
//
//	Optional<PaymentDetailsEntity> findByInvoiceHeaderId(Long invoiceHeaderId);

	Optional<PaymentDetailsEntity> findByInvoiceHeader(InvoiceHeaderEntity header);

	List<PaymentDetailsEntity> findByTypeofPaymentDetails(String typeofPaymentDetails);

	Optional<PaymentDetailsEntity>  findByInvoiceHeader_InvoiceHeaderId(Long invoiceHeaderId);

	@Query("SELECT SUM(pd.balanceAmount) FROM PaymentDetailsEntity pd " + "JOIN pd.invoiceHeader i "
			+ "WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalBalanceByType(@Param("type") String type);

	@Query("SELECT SUM(pd.advance) FROM PaymentDetailsEntity pd " + "JOIN pd.invoiceHeader i "
			+ "WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalReceivedByType(@Param("type") String type);

	@Query("SELECT SUM(pd.netTotal) FROM PaymentDetailsEntity pd " + "JOIN pd.invoiceHeader i "
			+ "WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalNetTotalByType(@Param("type") String type);

}
