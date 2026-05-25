package com.rytways.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ManageProject;
import com.rytways.model.ProjectBillEntity;
import com.rytways.service.ManageProjectService;

@RestController
@RequestMapping("/manageProject")
public class ManageProjectController {

	@Autowired
	private ManageProjectService service;

	@GetMapping("/getall")
	public List<ManageProject> getAll() {
		return service.getall();
	}

	@PostMapping("/create")
	public ManageProject create(@RequestBody ManageProject project) {

		return service.create(project);
	}

//	@PutMapping("/renewalProject")
//	public ManageProjectEntity renewalPayment(@RequestBody ManageProjectEntity manageProject) {
//		return service.renewalProjectAmc(manageProject.getProjectId(), manageProject.getProjectStartDate(), manageProject.getRenewalDate(), manageProject.getProjectEndDate(), manageProject.getProjectValue());
//	}
	@PutMapping("/newBill/{projectId}/{invoiceHeaderId}/{utilizedAmount}")
	public ProjectBillEntity bill(@PathVariable Long projectId, @PathVariable Long invoiceHeaderId,
			@PathVariable BigDecimal utilizedAmount) {
		return service.createBill(projectId, invoiceHeaderId, utilizedAmount);
	}

//	@GetMapping("/getBill/{projectId}")
//	public List<Map<String, Object>> getBill(@PathVariable Long projectId) {
////		return service.getBill(projectId);
//	}

	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}

	@PutMapping("/update/{id}")
	public ManageProject update(@PathVariable Long id, @RequestBody ManageProject project) {
		return service.update(id, project);
	}

	@PostMapping("/proposalCreate/{projectId}")
	public ManageProject proposalCreate(@PathVariable Long projectId, @RequestBody Map<String, String> data) {
		String scopeOfWork = data.get("scopeOfWork");
		String paymentTerms = data.get("paymentTerms");
		String notes = data.get("notes");
		String quatationDate = data.get("quatationDate");

		System.out.println("quatationDate" + quatationDate);
		return service.addScopeOfWork(projectId, scopeOfWork, paymentTerms, notes, quatationDate);
	}

//	@PostMapping("/addScopeOfWork/{projectId}/{scopeOfWork}")
//	public ManageProject addScopeOfWork(@PathVariable Long projectId, @RequestBody Map<String, String> data) {
//		String scopeOfWork = data.get("scopeOfWork");
//		return service.addScopeOfWork(projectId, scopeOfWork);
//	}

//	@PostMapping("/addPaymentTermsNotes/{projectId}")
//	public ManageProject addPaymentTerms(@PathVariable Long projectId, @RequestBody Map<String, String> data) {
//		String notes = data.get("notes");
//		String paymentTerms = data.get("paymentTerms");
//
//		service.addNotes(projectId, notes);
//		return service.addPaymentTerms(projectId, paymentTerms);
//	}

//	@PostMapping("/addNotes/{projectId}/{notes}")
//	public ManageProjectEntity addNotes(@PathVariable Long projectId, @PathVariable String notes) {
//		return service.addNotes(projectId, notes);
//	}

	@GetMapping("/printProposal/{projectId}")
	public ResponseEntity<byte[]> printProposal(@PathVariable Long projectId) {
		return service.generateProposalPdf(projectId);
	}

}
