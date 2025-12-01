package com.car.car_app_e.cont;

import java.io.FileOutputStream;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.car.car_app_e.model.Part_m;
import com.car.car_app_e.repo.Part_r;
import com.itextpdf.text.Document;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpSession;

@Controller
public class Bill_c {
	@Autowired
	private Part_r part_r;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@GetMapping("/Bill")
	public String Bill(Model model, HttpSession session) {
		
		String u_name =  (String) session.getAttribute("u_name");
		String u_id =  (String) session.getAttribute("u_id");
		String u_phone =  (String) session.getAttribute("u_phone");
		   
		 		if (u_name == null) {
		        return "redirect:/"; 
		    }

		    model.addAttribute("u_name", u_name); 
		    model.addAttribute("u_id", u_id); 
		    model.addAttribute("u_phone", u_phone); 
		    
		    List<Part_m> parts = part_r.getAllParts();
			 
		    model.addAttribute("parts", parts); 
		
		return "Bill";
	}
	
	@PostMapping("/bill_insert")
	public String Bill_insert(@RequestParam String u_id,
            @RequestParam String part_id,
            @RequestParam String qty,
            @RequestParam String total,
            RedirectAttributes redirectAttributes, 
            HttpSession session) {
		
		String idt = LocalDateTime.now()
	             .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"));
		
		if (part_id == null || part_id.isBlank()) {
    	    redirectAttributes.addFlashAttribute("res", "No part");
    	    return "redirect:/Bill";
    	}
    	if (qty == null || qty.isBlank() || Integer.parseInt(qty) <= 0) {
    	    redirectAttributes.addFlashAttribute("res", "No Quantity must be greater than 0");
    	    return "redirect:/Bill";
    	}
    	if (total == null || total.isBlank() || Double.parseDouble(total) <= 0) {
    	    redirectAttributes.addFlashAttribute("res", "No total amount");
    	    return "redirect:/Bill";
    	}
		
    	
    	final String[] billResult = new String[1];
        final String[] stockResult = new String[1];
    	
        jdbcTemplate.execute((con)->{
        	var cs = con.prepareCall("{call sp_ebill_insert(?,?,?,?,?,?)}");
            cs.setString(1, part_id);
            cs.setString(2, u_id);
            cs.setString(3, qty);
            cs.setString(4, total);
            cs.setString(5, idt);
            cs.registerOutParameter(6, java.sql.Types.VARCHAR);
            return cs;
        }, (CallableStatement cs) -> {   
            cs.execute();
            billResult[0] = cs.getString(6);
            return null;
        });
        
        jdbcTemplate.execute(
	             (con) -> {
	                 var cs = con.prepareCall("{call sp_update_stock_prod(?,?,?)}");
	                 cs.setString(1, part_id);
	                 cs.setString(2, qty);
	                 cs.registerOutParameter(3, java.sql.Types.VARCHAR);
	                 return cs;
	             },
	             (CallableStatement cs) -> {
	                 cs.execute();
	                 stockResult[0] = cs.getString(3); 
	                 return null;
	             }
	         );
    	
        Double grandTotal = jdbcTemplate.queryForObject(
        		"EXEC sp_ebill_grand_total ?",
        		Double.class, 
        		u_id);
        
        List<Part_m> purchasedParts = jdbcTemplate.query(
        		"SELECT p.part_name, p.part_price, b.part_qty, b.part_tot " +
            	        "FROM tbl_ebill b " +
            	        "INNER JOIN tbl_part p ON b.part_id = p.part_id " +
            	        "WHERE b.u_id = ?", 
            	        (rs, rowNum) -> {
            	            Part_m pm = new Part_m();
            	            pm.setPart_id(String.valueOf(rowNum + 1)); 
            	            pm.setPart_name(rs.getString("part_name"));
            	            pm.setPart_price(rs.getString("part_price"));
            	            pm.setPart_stock(rs.getString("part_qty"));  
            	            pm.setPart_image(rs.getString("part_tot"));  
            	            return pm;
            	        },
            	        u_id);
        
        redirectAttributes.addFlashAttribute("grandTotal", grandTotal);
        redirectAttributes.addFlashAttribute("purchasedParts", purchasedParts);
        
        redirectAttributes.addFlashAttribute("res", billResult[0] + 
        		" | Updated Stock: " + stockResult[0]);
        return "redirect:/Bill";
	}
	
	
	@GetMapping("/Cart")
	public String Cart(@RequestParam(required = false) String load,
            Model model, HttpSession session) {
		
		String u_name =  (String) session.getAttribute("u_name");
		String u_id =  (String) session.getAttribute("u_id");
		String u_phone =  (String) session.getAttribute("u_phone");
		   
		 		if (u_name == null) {
		        return "redirect:/"; 
		    }

		    model.addAttribute("u_name", u_name); 
		    model.addAttribute("u_id", u_id); 
		    model.addAttribute("u_phone", u_phone); 
		    
		    if ("true".equals(load)) {
		    	List<Part_m> purchasedParts = jdbcTemplate.query(
		    	        "SELECT p.part_name, p.part_price, b.part_qty, b.part_tot " +
		    	        "FROM tbl_ebill b " +
		    	        "INNER JOIN tbl_part p ON b.part_id = p.part_id " +
		    	        "WHERE b.u_id = ?",
		    	        (rs, rowNum) -> {
		    	            Part_m pm = new Part_m();
		    	            pm.setPart_id(String.valueOf(rowNum + 1)); 
		    	            pm.setPart_name(rs.getString("part_name"));
		    	            pm.setPart_price(rs.getString("part_price"));
		    	            pm.setPart_stock(rs.getString("part_qty"));  
		    	            pm.setPart_image(rs.getString("part_tot"));  
		    	            return pm;
		    	        },
		    	        u_id
		    	    );
		    	
		    	 Double grandTotal = jdbcTemplate.queryForObject(
		    	         "EXEC sp_ebill_grand_total ?", Double.class, u_id
		    	     );

		         model.addAttribute("purchasedParts", purchasedParts);
		         model.addAttribute("grandTotal", grandTotal);
		    }
		    
		return "Cart";
	}
	
	 @PostMapping("/generateBill")
	 public String generateBill(@RequestParam("u_id") String id, Model model) {
		 
		 List<Object[]> billData = new ArrayList<>();
	     String[] cusName = {""};
	     String[] cellNo = {""};
	     double[] grandTotal = {0.0};
		 
	     try {
	    	 
	    	 
	    	 jdbcTemplate.execute((ConnectionCallback<Void>) con -> {
	    		 CallableStatement cs = 
	            		 con.prepareCall("{call sp_ebill_details(?,?)}");
	             cs.setString(1, id);
	             cs.registerOutParameter(2, Types.VARCHAR);
	             boolean hasResult = cs.execute();
	             if (hasResult) {
	                 ResultSet rs = cs.getResultSet();
	                 int index = 1;
	                 while (rs.next()) {
	                     cusName[0] = rs.getString("u_name");
	                     cellNo[0] = rs.getString("u_phone");
	                     String pname = rs.getString("part_name");
	                     String price = rs.getString("part_price");
	                     String qty = rs.getString("part_qty");
	                     double total = rs.getDouble("part_tot");

	                     grandTotal[0] += total;

	                     billData.add(new Object[]{index++, pname, price, qty, total});
	                 }
	             }
	             return null;
	    	 });
	    	 
	    	 String userHome = System.getProperty("user.home");
	         String filePath = userHome + "/Desktop/" + cellNo[0] + ".pdf";
	         
	         Document doc = new Document();
	         PdfWriter.getInstance(doc, new FileOutputStream(filePath));
	         doc.open();
	         
	         doc.add(new Paragraph("KaaShiv InfoTech Pvt Ltd", 
	        		 FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
	         doc.add(new Paragraph("Bill Date: " + 
	        		 LocalDateTime.now()
	         .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"))));
	         doc.add(new Paragraph("Customer Name: " + cusName[0]));
	         doc.add(new Paragraph("Cell No: " + cellNo[0]));
	         doc.add(new Paragraph(" "));
	         
	         PdfPTable table = new PdfPTable(5);
	         table.setWidthPercentage(100);
	         table.setWidths(new float[]{1, 4, 2, 2, 2});
	         
	         table.addCell("S.No");
	         table.addCell("Part Name");
	         table.addCell("Price");
	         table.addCell("Qty");
	         table.addCell("Total");
	         
	         for (Object[] row : billData) {
	             for (Object col : row) {
	                 table.addCell(col.toString());
	             }
	         }
	         doc.add(table);
	         
	         doc.add(new Paragraph("\nGrand Total: " + 
	         grandTotal[0], FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));

	         doc.close();
	    	 
	     }
	     catch (Exception e) {
	         e.printStackTrace();
	         model.addAttribute("res", "Error: " + e.getMessage());
	         return "Cart";
	     }
		 
		 model.addAttribute("res", "PDF Generated Successfully!");
		 return "Cart";
	 }

}
