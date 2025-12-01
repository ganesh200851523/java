package com.car.car_app_e.cont;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.car.car_app_e.dto.Emp_log_dto;
import com.car.car_app_e.dto.Part_insdto;
import com.car.car_app_e.dto.User_get_dto;
import com.car.car_app_e.dto.User_insert_dto;
import com.car.car_app_e.dto.User_log_dto;
import com.car.car_app_e.model.Part_m;
import com.car.car_app_e.model.User_mod;
import com.car.car_app_e.repo.User_repo;

import PS.AES;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class User_c {
	
	@Autowired
	private User_repo  user_repo;
	
	

	@GetMapping("/User_signup")
	public String User_signup(Model model) {
		model.addAttribute("user_insert_dto", new User_insert_dto());
		return "User_signup";
	}
	
	@GetMapping("/User_login")
	public String User_login(Model model) {
		model.addAttribute("user_log_dto", new User_log_dto());
		return "User_login";
	}
	@PostMapping("/User_signup")
	public String User_signup(
			@Valid @ModelAttribute("user_insert_dto") User_insert_dto user_insert_dto,
			BindingResult result, Model model) {
		
		if(result.hasErrors()) {return "User_signup";}
		
		String epass = AES.encrypt(user_insert_dto.getU_pass());
		
		String idt = LocalDateTime.now()
		           .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"));
		
		String user_signup_res = user_repo.User_insert(
				user_insert_dto.getU_id(), 
				user_insert_dto.getU_name(), 
				user_insert_dto.getU_phone(), 
				user_insert_dto.getU_email(), 
				epass, idt);
		
		
		
		model.addAttribute("user_insert_dto", new User_insert_dto());
		model .addAttribute("user_signup_res", user_signup_res);
		return "User_signup";
	}
	
	@PostMapping("/User_login")
	public String User_login(
			@Valid @ModelAttribute("user_log_dto") User_log_dto user_log_dto,
			BindingResult result, Model model,
			HttpSession session) {
		
		if(result.hasErrors()) {return "User_login";}
		
		String epass = AES.encrypt(user_log_dto.getU_pass());
		 
		 Map<String, String> UserResult = 
				 user_repo.User_login(user_log_dto.getU_phone(), epass);
		
	        String u_name = UserResult.get("u_name");
	        String u_id = UserResult.get("u_id");
	        String result_log = UserResult.get("result_log");
	        String u_phone = user_log_dto.getU_phone();
		 
		
	        if ("Login successful".equalsIgnoreCase(result_log)) {
	        	
	        	session.setAttribute("u_name", u_name);   
                session.setAttribute("u_id", u_id);
                session.setAttribute("u_phone", u_phone);
	        	
	        		return "redirect:/User_dash";
	   
	        }
	        else {
	        	model.addAttribute("user_log_dto", new User_log_dto());
	            model.addAttribute("error", result_log); 
	            return "User_login"; 
	        }

	        
	}
	
	@GetMapping("/User_dash")
	public String User_dash(Model model, HttpSession session) {
		
		String u_name =  (String) session.getAttribute("u_name");

	    if (u_name == null) {
	        return "redirect:/"; 
	    }

	    model.addAttribute("u_name", u_name); 
		
		return "User_dash";
	}
	
	@GetMapping("/clogout")
	public String Clogout(HttpSession session) {
		session.invalidate();
		return "redirect:/";
	}
	
	@GetMapping("/User_reset")
	public String User_reset(Model model) {
//		 model.addAttribute("getDto", new User_get_dto());
	        model.addAttribute("editDto", new User_insert_dto());
		return "User_reset";
	}
	
	@PostMapping("/user-search")
	public String searchPart(@RequestParam("u_id") String u_id,Model model) {

	    Map<String, Object> res = user_repo.getUserById(u_id);

	    User_mod user = (User_mod) res.get("user");
	    
	    String resultMsg = (String) res.get("result");

	    if (user != null) {
	        User_insert_dto dto = new User_insert_dto();
	        
	        dto.setU_id(user.getU_id());
	        dto.setU_name(user.getU_name());
	        dto.setU_email(user.getU_email());
	        dto.setU_pass(AES.decrypt(user.getU_pass()));
	        dto.setU_phone(user.getU_phone());
	        
	        
	        model.addAttribute("editDto", dto);
	    } else {
	        model.addAttribute("editDto", new User_insert_dto());
	    }

	    model.addAttribute("result", resultMsg);
	   
	    return "User_reset";
	}
	
	@PostMapping("/user-update")
	public String updateUser(
	        @Valid @ModelAttribute("editDto") User_insert_dto dto,
	        BindingResult result,
	        Model model) {

	    if (result.hasErrors()) {
	        model.addAttribute("result", "Validation failed!");
	        return "User_reset";
	    }

	    // Encrypt password before update
	    String encPass = AES.encrypt(dto.getU_pass());

	    String res = user_repo.updateUser(
	            dto.getU_id(),
	            dto.getU_name(),
	            dto.getU_phone(),
	            dto.getU_email(),
	            encPass
	    );

	    model.addAttribute("result", res);
	    model.addAttribute("editDto", dto);

	    return "User_reset";
	}

	@PostMapping("/udelete")
	public String deletePart(@RequestParam("u_id") String pid,
	                         Model model) {
	  
		
	        String result = user_repo.delete(pid);
	        model.addAttribute("result", result);
	    

	        model.addAttribute("editDto", new User_insert_dto());

		    return "User_reset";
	}
}
