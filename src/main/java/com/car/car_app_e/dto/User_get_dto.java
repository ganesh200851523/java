package com.car.car_app_e.dto;

import jakarta.validation.constraints.NotBlank;

public class User_get_dto {

	@NotBlank(message = "NEED ID----")
	private String u_id;

	public String getU_id() {
		return u_id;
	}

	public void setU_id(String u_id) {
		this.u_id = u_id;
	}
	
	
}
