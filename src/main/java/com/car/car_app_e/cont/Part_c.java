package com.car.car_app_e.cont;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.car.car_app_e.dto.Part_insdto;
import com.car.car_app_e.model.Emp_mod;
import com.car.car_app_e.model.Part_m;
import com.car.car_app_e.repo.Emp_repo;
import com.car.car_app_e.repo.Part_r;

import jakarta.validation.Valid;

@Controller
public class Part_c {

	@Autowired
    private Part_r part_r;

    @Autowired
    private Emp_repo emp_repo;
    
    private static final String UPLOAD_DIR = "D:\\eclipse_workspace\\car_app_e\\src\\main\\resources\\static\\simg";
	
	@GetMapping("/part")
	public String Part(Model model) {
		
		List<Emp_mod> admins = emp_repo.Emp_admin();
        List<Part_m> parts = part_r.getAllParts();
        
        model.addAttribute("admins", admins);
        model.addAttribute("partDto", new Part_insdto());  
        model.addAttribute("parts", parts);  
        
		return "part";
	}
	
	@PostMapping("/part")
    public String insertPart(@Valid @ModelAttribute("partDto") Part_insdto dto,
                             BindingResult resultBinding,
                             @RequestParam("pimageFile") MultipartFile file,
                             Model model) {
		
		 if (resultBinding.hasErrors()) {
			 	List<Emp_mod> admins = emp_repo.Emp_admin();
	            model.addAttribute("admins", admins);
	            return "part";
	        }
		
		 String imageName = null;

	        try {
	            if (!file.isEmpty()) {
	                imageName = file.getOriginalFilename();

	               
	                File uploadDir = new File(UPLOAD_DIR);
	                if (!uploadDir.exists()) {
	                    uploadDir.mkdirs();
	                }

	               
	                Path path = Paths.get(UPLOAD_DIR, imageName);
	                file.transferTo(path.toFile());  
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	            model.addAttribute("result", "❌ Image upload failed: " + e.getMessage());
	            List<Emp_mod> admins = emp_repo.Emp_admin();
	            model.addAttribute("admins", admins);
	            return "Part";
	        }

	        String result = part_r.insertPart(dto, imageName);
	        model.addAttribute("result", result);

	       
	        List<Emp_mod> admins = emp_repo.Emp_admin();
	        model.addAttribute("admins", admins);
	        model.addAttribute("partDto", new Part_insdto());
	        model.addAttribute("parts", part_r.getAllParts());
		return "part";
	}
	
	@PostMapping("/search")
	public String searchPart(@RequestParam("part_id") String pid, 
			Model model) {
		
	    Map<String, Object> res = part_r.getPartById(pid);

	    Part_m part = (Part_m) res.get("part");
	    
	    String resultMsg = (String) res.get("result");

	    if (part != null) {
	        Part_insdto dto = new Part_insdto();
	        
	        dto.setPart_id(part.getPart_id());
	        dto.setEmp_id(part.getEmp_id());
	        dto.setPart_name(part.getPart_name());
	        dto.setPart_detail(part.getPart_detail());
	        dto.setPart_mdate(part.getPart_mdate());
	        dto.setPart_price(part.getPart_price());
	        dto.setPart_stock(part.getPart_stock());
	        dto.setPart_image(part.getPart_image());
	        
	        model.addAttribute("partDto", dto);
	    } else {
	        model.addAttribute("partDto", new Part_insdto());
	    }

	    model.addAttribute("result", resultMsg);
	    model.addAttribute("admins", emp_repo.Emp_admin());
	    model.addAttribute("parts", part_r.getAllParts()); 
	    return "part";
	}
	
	@PostMapping("/update")
	public String updatePart(
	        @Valid @ModelAttribute("partDto") Part_insdto dto,
	        BindingResult bindingResult,
	        @RequestParam("pimageFile") MultipartFile file,
	        Model model) {

	    if (bindingResult.hasErrors()) {
	        model.addAttribute("result", "Validation failed!");
	        model.addAttribute("admins", emp_repo.Emp_admin());
	        return "part";
	    }
	    
	    try {
	    	
	    	String oldImageName = dto.getPart_image();
	    	
	    	if (!file.isEmpty()) {
	    		 String newFileName = file.getOriginalFilename();
	    		 
	    		 File saveFile = new File(UPLOAD_DIR, newFileName);
		            file.transferTo(saveFile);
		            
		            if (oldImageName != null && !oldImageName.isBlank()) {
		                File oldFile = new File(UPLOAD_DIR, oldImageName);
		                if (oldFile.exists()) {
		                    boolean deleted = oldFile.delete();
		                    System.out.println("Deleted old file: " + deleted);
		                }
		            }

		            dto.setPart_image(newFileName);
	    	}
	    	
	    	 String res = part_r.updatePart(dto);
		        model.addAttribute("result", res);
	    	
	    }
	    catch (Exception e) {
	        e.printStackTrace();
	        model.addAttribute("result", "❌ Error updating part: " + e.getMessage());
	    }
	    
	    model.addAttribute("admins", emp_repo.Emp_admin());
	    model.addAttribute("partDto", new Part_insdto());
	    model.addAttribute("parts", part_r.getAllParts());
	    return "part";
	}
	
	@PostMapping("/delete")
	public String deletePart(@RequestParam("part_id") String pid,
	                         @RequestParam("part_image") String imageName,
	                         Model model) {
	    try {
	        String result = part_r.deletePart(pid, imageName);
	        model.addAttribute("result", result);
	    } catch (Exception e) {
	        e.printStackTrace();
	        model.addAttribute("result", "❌ Error deleting part: " + e.getMessage());
	    }

	    model.addAttribute("admins", emp_repo.Emp_admin());
	    model.addAttribute("partDto", new Part_insdto());
	    model.addAttribute("parts", part_r.getAllParts());
	    return "part";
	}



}
