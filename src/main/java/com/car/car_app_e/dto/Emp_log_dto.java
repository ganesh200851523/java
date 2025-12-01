package com.car.car_app_e.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class Emp_log_dto {

	@NotBlank(message = "Eneter email--")
	@Email(message = "Invalid e-mail format")
	private String emp_email;
	
	@NotBlank(message = "Eneter Pass--")
	@Pattern(
 regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{4,}$",
 message = "Password must contain 1 uppercase, 1 lowercase, 1 number, 1 special character"
	    )
	private String emp_pass;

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
