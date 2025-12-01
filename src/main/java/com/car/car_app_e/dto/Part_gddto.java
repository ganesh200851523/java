package com.car.car_app_e.dto;

import jakarta.validation.constraints.NotBlank;

public class Part_gddto {

	@NotBlank(message = "Product ID is required")
	private String part_id;

	public String getPart_id() {
		return part_id;
	}

	public void setPart_id(String part_id) {
		this.part_id = part_id;
	}
	
	
}
