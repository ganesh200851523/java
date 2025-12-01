package com.car.car_app_e.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Part_insdto {

	@NotBlank(message = "Product ID is required")
	private String part_id;
	@NotBlank(message = "Emp ID is required")
	private String emp_id;
	@NotBlank(message = "Product name is required")
	private String part_name;
	@NotBlank(message = "Product detail is required")
	@Size(min = 2, max = 500, message = "Detail must be between 5 and 500 characters")
	private String part_detail;
	@NotBlank(message = "Product M DATE is required")
	private String part_mdate;
	@NotBlank(message = "Product price is required")
	private String part_price;
	@NotBlank(message = "Product stock is required")
	private String part_stock;
	
	private String part_image;
	
	private String idt;

	public String getPart_id() {
		return part_id;
	}

	public void setPart_id(String part_id) {
		this.part_id = part_id;
	}

	public String getEmp_id() {
		return emp_id;
	}

	public void setEmp_id(String emp_id) {
		this.emp_id = emp_id;
	}

	public String getPart_name() {
		return part_name;
	}

	public void setPart_name(String part_name) {
		this.part_name = part_name;
	}

	public String getPart_detail() {
		return part_detail;
	}

	public void setPart_detail(String part_detail) {
		this.part_detail = part_detail;
	}

	public String getPart_mdate() {
		return part_mdate;
	}

	public void setPart_mdate(String part_mdate) {
		this.part_mdate = part_mdate;
	}

	public String getPart_price() {
		return part_price;
	}

	public void setPart_price(String part_price) {
		this.part_price = part_price;
	}

	public String getPart_stock() {
		return part_stock;
	}

	public void setPart_stock(String part_stock) {
		this.part_stock = part_stock;
	}

	public String getPart_image() {
		return part_image;
	}

	public void setPart_image(String part_image) {
		this.part_image = part_image;
	}

	public String getIdt() {
		return idt;
	}

	public void setIdt(String idt) {
		this.idt = idt;
	}
	
	
}
