package com.car.car_app_e.repo;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;


import com.car.car_app_e.dto.Part_insdto;
import com.car.car_app_e.model.Part_m;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

@Repository
public class Part_r {

	 @PersistenceContext
	    private EntityManager entityManager;
	 
	 public String insertPart(Part_insdto dto, String imageName) {
	        StoredProcedureQuery query = entityManager
	                .createStoredProcedureQuery("sp_insert_prod")
	                .registerStoredProcedureParameter("pid", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("uid", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("pname", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("pdtl", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("pdate", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("pprice", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("pstock", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("pimage", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("idt", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("result", String.class, ParameterMode.OUT);

	        query.setParameter("pid", dto.getPart_id());
	        query.setParameter("uid", dto.getEmp_id());
	        query.setParameter("pname", dto.getPart_name());
	        query.setParameter("pdtl", dto.getPart_detail());
	        query.setParameter("pdate", dto.getPart_mdate());
	        query.setParameter("pprice", dto.getPart_price());
	        query.setParameter("pstock", dto.getPart_stock());
	        
	        query.setParameter("pimage", imageName); 
	        query.setParameter("idt", java.time.LocalDateTime.now()
	                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a")));

	        query.execute();
	        return (String) query.getOutputParameterValue("result");
}
	 
	 @SuppressWarnings("unchecked")
	    public Map<String, Object> getPartById(String pid) {
	        StoredProcedureQuery query = entityManager
	          .createStoredProcedureQuery("sp_get_id_part", Part_m.class);

	        query.registerStoredProcedureParameter("pid", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("result", String.class, ParameterMode.OUT);

	        query.setParameter("pid", pid);

	       
	        boolean hasResultSet = query.execute();

	        List<Part_m> parts = new ArrayList<>();
	        
	        if (hasResultSet) {
	            parts = query.getResultList();
	        }

	        String resultMsg = (String) query.getOutputParameterValue("result");

	        Map<String, Object> response = new HashMap<>();
	        response.put("result", resultMsg);
	        response.put("part", parts.isEmpty() ? null : parts.get(0));
	        return response;
	    }

	 public String updatePart(Part_insdto dto) {
	        StoredProcedureQuery query = 
	        		entityManager.createStoredProcedureQuery("sp_upd_prod");

	        query.registerStoredProcedureParameter("pid", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("uid", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("pname", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("pdtl", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("pdate", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("pprice", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("pstock", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("pimage", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("idt", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("result", String.class, ParameterMode.OUT);

	        query.setParameter("pid", dto.getPart_id());
	        query.setParameter("uid", dto.getEmp_id());
	        query.setParameter("pname", dto.getPart_name());
	        query.setParameter("pdtl", dto.getPart_detail());
	        query.setParameter("pdate", dto.getPart_mdate());
	        query.setParameter("pprice", dto.getPart_price());
	        query.setParameter("pstock", dto.getPart_stock());
	        query.setParameter("pimage", dto.getPart_image() == null ? "" : dto.getPart_image());
	        query.setParameter("idt", 
	        		java.time.LocalDateTime.now()
	                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a")));

	        query.execute();
	        return (String) query.getOutputParameterValue("result");
	    }
	 
	 public String deletePart(String pid, String imageName) {
	        StoredProcedureQuery query = entityManager
	                .createStoredProcedureQuery("sp_del_prod");

	        query.registerStoredProcedureParameter("pid", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("result", String.class, ParameterMode.OUT);

	        query.setParameter("pid", pid);
	        query.execute();

	        String resultMsg = (String) query.getOutputParameterValue("result");

	        // Delete image from project folder if DB deletion succeeded
	        if ("Product DELETED successfully".equalsIgnoreCase(resultMsg)) {
	            if (imageName != null && !imageName.isBlank()) {
	                File file = new File("D:\\eclipse_workspace\\car_app_e\\src\\main\\resources\\static\\simg", imageName);
	                if (file.exists()) {
	                    boolean deleted = file.delete();
	                    System.out.println("Image deleted: " + deleted);
	                }
	            }
	        }

	        return resultMsg;
	    }

	    public List<Part_m> getAllParts() {
	        return entityManager
	                .createNativeQuery("SELECT * FROM tbl_part", Part_m.class)
	                .getResultList();
	    }

	    
}
