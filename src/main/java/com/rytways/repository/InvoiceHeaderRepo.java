package com.rytways.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceHeaderEntity;

@Repository
public interface InvoiceHeaderRepo
		extends JpaRepository<InvoiceHeaderEntity, Long>, JpaSpecificationExecutor<InvoiceHeaderEntity> {
	boolean existsByInvoiceNo(String invoiceNo);

	List<InvoiceHeaderEntity> findByTypeOfInvoiceHeader(String typeOfInvoiceHeader);

	@Query("SELECT SUM(p.netTotal) FROM InvoiceHeaderEntity i JOIN i.paymentDetails p WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalByInvoiceType(@Param("type") String type);

	InvoiceHeaderEntity findTopByTypeOfInvoiceHeaderAndInvoiceNoStartingWithOrderByInvoiceNoDesc(
			String typeOfInvoiceHeader, String prefix);

	@Query(value = "SELECT invoice_no FROM invoice_header_entity " + "WHERE invoice_no LIKE CONCAT('%', :year, '%') "
			+ "AND type_of_invoice_header = 'SALES' "
			+ "ORDER BY CAST(RIGHT(invoice_no, 3) AS UNSIGNED) DESC LIMIT 1", nativeQuery = true)
	String findMaxInvoiceByYear(@Param("year") String year);

	List<InvoiceHeaderEntity> findByTypeOfInvoiceHeaderAndCustomer_CustomerId(String typeOfHeader, Long customerId);

	InvoiceHeaderEntity findByInvoiceHeaderId(Long invoiceHeaderId);

	@Query(value = "SELECT MAX(CAST(SUBSTRING(invoice_no, LENGTH(:prefix) + 1) AS UNSIGNED)) "
			+ "FROM invoice_header_entity " + "WHERE type_of_invoice_header = 'SALES' "
			+ "AND invoice_no LIKE CONCAT(:prefix, '%')", nativeQuery = true)
	Integer findMaxSuffixByPrefix(@Param("prefix") String prefix);

//	List<InvoiceHeaderEntity> findByTypeOfInvoiceDetails(String typeOfInvoiceDetails);

	@Query(value = "SELECT * FROM invoice_header_entity i WHERE " + "i.type_of_invoice_header = :type AND "
			+ "MONTH(i.invoice_date) = MONTH(CURRENT_DATE) AND " + "YEAR(i.invoice_date) = YEAR(CURRENT_DATE) "
			+ "ORDER BY i.invoice_date DESC, i.invoice_header_id DESC", nativeQuery = true)
	List<InvoiceHeaderEntity> findAllByInvoiceTypeAndCurrentMonth(@Param("type") String type);

//
	@Query(value = "SELECT * FROM invoice_header_entity i WHERE " + "i.type_of_invoice_header = :type AND "
			+ "MONTH(i.invoice_date) = MONTH(CURRENT_DATE) AND " + "YEAR(i.invoice_date) = YEAR(CURRENT_DATE) "
			+ "ORDER BY i.invoice_date DESC", nativeQuery = true)
	List<InvoiceHeaderEntity> findAllByInvoiceTypeAndCurrentMonthSortByDate(@Param("type") String type);

	@Query("SELECT ih FROM InvoiceHeaderEntity ih WHERE ih.typeOfInvoiceHeader = :type "
			+ "AND (:fromDate IS NULL OR ih.invoiceDate >= :fromDate) "
			+ "AND (:toDate IS NULL OR ih.invoiceDate <= :toDate)")
	List<InvoiceHeaderEntity> findByTypeOfInvoiceHeaderAndDateRange(@Param("type") String type,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);
}
