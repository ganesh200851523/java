package com.car.car_app_e.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class User_log_dto {

	@NotBlank(message = "NEED PHONE----")
	@Pattern(regexp = "^[6-9]\\d{9}$", 
    message = "Must be 10 digits starting with 6-9")
	private String u_phone;
	
	@NotBlank(message = "NEED PASSWORD----")
	@Pattern(
regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{4,}$",
message = "Password must contain 1 uppercase, 1 lowercase, 1 number, 1 special character"
				    )
	private String u_pass;

	public String getU_phone() {
		return u_phone;
	}

	public void setU_phone(String u_phone) {
		this.u_phone = u_phone;
	}

	public String getU_pass() {
		return u_pass;
	}

	public void setU_pass(String u_pass) {
		this.u_pass = u_pass;
	}
	
	
}
