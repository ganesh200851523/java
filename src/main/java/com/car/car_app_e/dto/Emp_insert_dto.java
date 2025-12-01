package com.car.car_app_e.dto;

import jakarta.validation.constraints.*;

public class Emp_insert_dto {
	
	@NotBlank(message = "Eneter ID--")
	private String emp_id;
	
	@NotBlank(message = "Eneter name--")
	@Pattern(regexp = "^[A-Za-z ]{2,50}$",
	message = "Name must be 2–50 alphabetic characters")
	private String emp_name;
	
	@NotBlank(message = "Eneter phone--")
	@Pattern(regexp = "^[6-9]\\d{9}$", 
    message = "Must be 10 digits starting with 6-9")
	private String emp_phone;
	
	@NotBlank(message = "Eneter email--")
	@Email(message = "Invalid e-mail format")
	private String emp_email;
	
	@NotBlank(message = "Eneter Pass--")
	@Pattern(
 regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{4,}$",
 message = "Password must contain 1 uppercase, 1 lowercase, 1 number, 1 special character"
	    )
	private String emp_pass;
	
	public String getEmp_id() {
		return emp_id;
	}
	public void setEmp_id(String emp_id) {
		this.emp_id = emp_id;
	}
	public String getEmp_name() {
		return emp_name;
	}
	public void setEmp_name(String emp_name) {
		this.emp_name = emp_name;
	}
	public String getEmp_phone() {
		return emp_phone;
	}
	public void setEmp_phone(String emp_phone) {
		this.emp_phone = emp_phone;
	}
	public String getEmp_email() {
		return emp_email;
	}
	public void setEmp_email(String emp_email) {
		this.emp_email = emp_email;
	}
	public String getEmp_pass() {
		return emp_pass;
	}
	public void setEmp_pass(String emp_pass) {
		this.emp_pass = emp_pass;
	}
	
	
}
