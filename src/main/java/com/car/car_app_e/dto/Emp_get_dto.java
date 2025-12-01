package com.car.car_app_e.dto;

import jakarta.validation.constraints.NotBlank;

public class Emp_get_dto {

	@NotBlank(message = "Eneter ID--")
	private String emp_id;

	public String getEmp_id() {
		return emp_id;
	}

	public void setEmp_id(String emp_id) {
		this.emp_id = emp_id;
	}
	
	
}
