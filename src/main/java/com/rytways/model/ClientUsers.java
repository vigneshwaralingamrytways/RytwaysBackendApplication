package com.rytways.model;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.Size;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ClientUsers extends BaseEntity{
	
	 	@Id
	    @GeneratedValue(strategy= GenerationType.AUTO,generator="native")
	    @GenericGenerator(name = "native",strategy = "native")
	    private int UserId;
	 	
	 //	@NotBlank(message="Name must not be blank")
	    @Size(min=3, message="Name must be at least 3 characters long")
	    private String userName;
	 	
	 	
	 //	@NotBlank(message="Name must not be blank")
	//    @Pattern(regexp="""^(?=.*[a-z])(?=.*\d)(?=.*[A-Z]).{8,50}$""", message="Name must be at least 3 characters long")
	 	private String Password;
	 	
	 	
	 //	@NotBlank(message="Name must not be blank")
	    @Size(min=3, message="Name must be at least 3 characters long")
	 	private String personName;
	 	
	 	
	// 	@NotBlank(message="Email must not be blank")
	   // @Email(message = "Please provide a valid email address" )
	 	private String Email;
	 	
	//	@NotBlank(message="Please Select Reporting Manager")
	 ///	@Range(min = 0, max = 10, message="Please select a valid Reporting Manager")
		private int ReportingManager = 0;
	 	
		
	//	@NotBlank(message="Please Select Role")
	 //	@Range(min = 0, max = 10, message="Please select a valid Role")
		private int roleId = 13;
		
		@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	    @JoinColumn(name = "roleId",nullable = false,insertable=false,updatable=false)
	 	private Roles role;
		
	 //	@NotBlank(message="Please Select Region")
	 	//@Range(min = 0, max = 10, message="Please select a valid Reporting Manager")
	 	private int Region = 0;
	 	
	 //	@NotBlank(message="Mobile number must not be blank")
	  //  @Pattern(regexp="(^$|[0-9]{10})",message = "Mobile number must be 10 digits")
	    private String PhoneNo;
	    
		@Column(name = "reset_password_token")
	    private String resetPasswordToken;
		
		private String userType;
		
		private String netiqeCode;
		
		@Transient
		private String newPassword;
		
		private Long customerId;
		
		@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
		@JoinColumn(name = "customerId",nullable = false,insertable =  false, updatable = false)
	 	private ManageCustomerEntity customer;
	
}
