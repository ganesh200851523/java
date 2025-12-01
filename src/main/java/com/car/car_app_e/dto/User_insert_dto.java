package com.car.car_app_e.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class User_insert_dto {

	@NotBlank(message = "NEED ID----")
	private String u_id;
	
	@NotBlank(message = "NEED NAME----")
	@Pattern(regexp = "^[A-Za-z ]{2,50}$",
	message = "Name must be 2–50 alphabetic characters")
	private String u_name;
	
	@NotBlank(message = "NEED PHONE----")
	@Pattern(regexp = "^[6-9]\\d{9}$", 
    message = "Must be 10 digits starting with 6-9")
	private String u_phone;
	
	@NotBlank(message = "NEED EMAIL----")
	@Email(message = "INVALID EMAIL------")
	private String u_email;
	
	@NotBlank(message = "NEED PASSWORD----")
	@Pattern(
regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{4,}$",
message = "Password must contain 1 uppercase, 1 lowercase, 1 number, 1 special character"
				    )
	private String u_pass;

	public String getU_id() {
		return u_id;
	}

	public void setU_id(String u_id) {
		this.u_id = u_id;
	}

	public String getU_name() {
		return u_name;
	}

	public void setU_name(String u_name) {
		this.u_name = u_name;
	}

	public String getU_phone() {
		return u_phone;
	}

	public void setU_phone(String u_phone) {
		this.u_phone = u_phone;
	}

	public String getU_email() {
		return u_email;
	}

	public void setU_email(String u_email) {
		this.u_email = u_email;
	}

	public String getU_pass() {
		return u_pass;
	}

	public void setU_pass(String u_pass) {
		this.u_pass = u_pass;
	}
	
	

}
