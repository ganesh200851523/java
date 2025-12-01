package com.car.car_app_e.cont;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;


import com.car.car_app_e.dto.Emp_get_dto;
import com.car.car_app_e.dto.Emp_insert_dto;
import com.car.car_app_e.dto.Emp_log_dto;
import com.car.car_app_e.model.Emp_mod;
import com.car.car_app_e.repo.Emp_repo;

import PS.AES;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class Emp_c {
	
	@Autowired
	private Emp_repo emp_repo;

	@GetMapping("/Emp_signup")
	public String Emp_signup(Model model) {
		model.addAttribute("emp_insert_dto", new Emp_insert_dto()); // reset page
		return "Emp_signup";
	}
	
	@PostMapping("/Emp_signup")
	public String Emp_signup(Model model,
			@Valid @ModelAttribute("emp_insert_dto") Emp_insert_dto emp_insert_dto,
			BindingResult result) {
		
		if(result.hasErrors()) {return "Emp_signup";}
		
		
		 String role;
	        if (emp_insert_dto.getEmp_email().endsWith(".a@kaashi.com")) {
	            role = "admin";
	        } else if (emp_insert_dto.getEmp_email().endsWith(".e@kaashi.com")) {
	            role = "employee";
	        } else {
	            model.addAttribute("spResult", 
	           "Invalid email domain. Use .a@kaashi.com (admin) or .e@kaashi.com (employee).");
	            return "Emp_signup";
	        }
	        
	        String epass = AES.encrypt(emp_insert_dto.getEmp_pass());
	        
	        String idt = LocalDateTime.now()
	           .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"));
		
		String sp_result = emp_repo.Emp_insert(emp_insert_dto.getEmp_id(), 
				emp_insert_dto.getEmp_name(), 
				emp_insert_dto.getEmp_phone(), 
				emp_insert_dto.getEmp_email(), epass, role, idt);
		
		model.addAttribute("emp_insert_dto", new Emp_insert_dto());
		model.addAttribute("sp_result", sp_result);
		return "Emp_signup";
	}
	
	@GetMapping("/Emp_login")
	public String Emp_login(Model model) {
		model.addAttribute("emp_log_dto", new Emp_log_dto()); // reset page
		return "Emp_login";
	}
	
	@PostMapping("/Emp_login")
	public String Emp_login(Model model,
			@Valid @ModelAttribute("emp_log_dto") Emp_log_dto emp_log_dto,
			BindingResult result, HttpSession session) {
		
		if(result.hasErrors()) {return "Emp_login";}
		
		
		 String epass = AES.encrypt(emp_log_dto.getEmp_pass());
		 
		 Map<String, String> loginResult = 
				 emp_repo.Emp_login(emp_log_dto.getEmp_email(), 
						 epass);
		 
		 String result_log = loginResult.get("result");
	        String emp_role = loginResult.get("emp_role");
	        String emp_name = loginResult.get("emp_name");
		 
		
	        if ("Login successful".equalsIgnoreCase(result_log)) {
	        	if("admin".equalsIgnoreCase(emp_role)) {
	        		session.setAttribute("emp_name", emp_name);
	        		return "redirect:/Emp_dash";
	        	}
	        	else {
	        		model.addAttribute("emp_log_dto", new Emp_log_dto());
		            model.addAttribute("error", "ONLY ADMINS CAN ENTER-----"); 
		            return "Emp_login";
	        	}
	        	
	        }
	        else {
	        	model.addAttribute("emp_log_dto", new Emp_log_dto());
	            model.addAttribute("error", result_log); 
	            return "Emp_login"; 
	        }

	}
	
	@GetMapping("/Emp_dash")
	public String Emp_dash(HttpSession session, Model model) {
	    String emp_name = (String) session.getAttribute("emp_name");

	    if (emp_name == null) {
	        return "redirect:/Emp_login";
	    }

	    model.addAttribute("emp_name", emp_name);
	    return "Emp_dash";   // <-- FIX (not redirect)
	}

	
	 @GetMapping("/logout")
	 public String logout(HttpSession session) {
	     session.invalidate();   //clears session
	     return "redirect:/Emp_login";
	 }
	
	 @GetMapping("/getUser")
	 public String getUserForm(Model model) {
	     model.addAttribute("getDto", new Emp_get_dto());
	     model.addAttribute("editUser", new Emp_insert_dto());   // 👈 add default empty
	     model.addAttribute("deleteDto", new Emp_get_dto());     // 👈 add default empty
	     return "Emp_reset";
	 }
	 
	 @PostMapping("/getUser")
	 public String processGetUser(@Valid @ModelAttribute("getDto") 
	 Emp_get_dto getDto,
	         BindingResult bindingResult,
	                              Model model) {
		 
		 if (bindingResult.hasErrors()) {
	         model.addAttribute("editUser", new Emp_insert_dto());
	         model.addAttribute("deleteDto", new Emp_get_dto());
	         return "Emp_reset";
	     }
		 
		 List<Emp_mod> users = emp_repo.Emp_get_id(getDto.getEmp_id());
	     model.addAttribute("getDto", getDto);
	     model.addAttribute("deleteDto", new Emp_get_dto());
	     
	     if (users.isEmpty()) {
	         model.addAttribute("res", "no id found");
	         model.addAttribute("editUser", new Emp_insert_dto()); // 👈 avoid null
	     }
	     else {
	    	 Emp_mod user = users.get(0);
	    	 
	    	 if (user.getEmp_pass() != null) {
	             user.setEmp_pass(AES.decrypt(user.getEmp_pass()));
	         }
	    	 
	    	 Emp_mod editDto = new Emp_mod();
	         editDto.setEmp_id(user.getEmp_id());
	         editDto.setEmp_name(user.getEmp_name());
	         editDto.setEmp_phone(user.getEmp_phone());
	         editDto.setEmp_email(user.getEmp_email());
	         editDto.setEmp_pass(user.getEmp_pass());
	         editDto.setEmp_role(user.getEmp_role());
	         editDto.setIdt(user.getIdt());
	         
	         

	         model.addAttribute("empData", users);
	         model.addAttribute("editUser", editDto);
	         model.addAttribute("res", "DATA FETCHED====");
	    	 
	     }
		 return "Emp_reset";
	 }
	 
	 @PostMapping("/updateUser")
	 public String updateUser(
			 @Valid @ModelAttribute("editUser") Emp_insert_dto dto,
	                          BindingResult bindingResult,
	                          Model model) {
	     model.addAttribute("getDto", new Emp_get_dto());
	     model.addAttribute("deleteDto", new Emp_get_dto());
	     
	     if (bindingResult.hasErrors()) {
	         model.addAttribute("res", "❌ Validation failed. Fix errors below.");
	         return "Emp_reset"; 
	     }
	     
	     
	     try {
	         String result = emp_repo.Emp_update(dto);
	         model.addAttribute("res", result);
	         model.addAttribute("editUser", dto);
	     } 
	     catch (IllegalArgumentException ex) {
	         model.addAttribute("res", ex.getMessage());
	     }
	     return "Emp_reset"; 
	 }
	 
	 @PostMapping("/deleteUser")
	 public String deleteUser(
			 @Valid @ModelAttribute("deleteDto") Emp_get_dto dto,
	                          BindingResult bindingResult,
	                          Model model) {
	     model.addAttribute("getDto", new Emp_get_dto());
	     model.addAttribute("editUser", new Emp_insert_dto());

	     if (bindingResult.hasErrors()) {
	         model.addAttribute("res", "Validation failed");
	         return "Emp_reset";
	     }

	     String result = emp_repo.Emp_delete(dto.getEmp_id());
	     model.addAttribute("res", result);

	     model.addAttribute("deleteDto", new Emp_get_dto());
	     return "Emp_reset";
	 }
	 
	 @GetMapping("/allUsers")
	    public String showAllUsers(Model model) {
	        List<Emp_mod> users = emp_repo.Emp_all();
	        
	            for (Emp_mod u : users) {
	                String enc = u.getEmp_pass();
	                        String dec = AES.decrypt(enc);
	                        u.setEmp_pass(dec);
	        }
	        model.addAttribute("allUsers", users);
	        return "Emp_all";
	    }
}
