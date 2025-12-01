package com.car.car_app_e.cont;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class Home_c {

	@GetMapping("/")
	public String Home() {
		return "Home";
	}
	
	@GetMapping("/Home_welcome")
	public String Home_welcome() {
		return "Home_welcome";		
	}
	

}
