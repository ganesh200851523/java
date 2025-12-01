package com.car.car_app_e.repo;

import java.io.File;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.car.car_app_e.dto.User_get_dto;
import com.car.car_app_e.dto.User_insert_dto;
import com.car.car_app_e.model.Part_m;
import com.car.car_app_e.model.User_mod;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

@Repository
public class User_repo {

	@PersistenceContext
	private EntityManager  entityManager;
	@Autowired
    private JdbcTemplate jdbcTemplate;
	
	public String User_insert(String u_id,String u_name,
			String u_phone,String u_email,
			String u_pass,String idt) {
		StoredProcedureQuery qurey = entityManager
				.createStoredProcedureQuery("sp_user_ins")
				.registerStoredProcedureParameter("u_id", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("u_name", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("u_phone", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("u_email", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("u_pass", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("idt", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);
		qurey.setParameter("u_id", u_id);
		qurey.setParameter("u_name", u_name);
		qurey.setParameter("u_phone", u_phone);
		qurey.setParameter("u_email", u_email);
		qurey.setParameter("u_pass", u_pass);
		qurey.setParameter("idt", idt);
		qurey.execute();
		return (String)qurey.getOutputParameterValue("res");
	}
	
	public Map<String,String> User_login(String u_phone,
			String u_pass){
		 StoredProcedureQuery query = entityManager
	                .createStoredProcedureQuery("sp_user_login")
	                .registerStoredProcedureParameter("u_phone", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("u_pass", String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("u_name", String.class, ParameterMode.OUT)
	                .registerStoredProcedureParameter("u_id", String.class, ParameterMode.OUT)
	                .registerStoredProcedureParameter("result", String.class, ParameterMode.OUT);
	   
	        query.setParameter("u_phone", u_phone);
	        query.setParameter("u_pass", u_pass);

	        query.execute();
	        
	        Map<String,String> result = new HashMap<String, String>(); 
	        
	        result.put("u_name", (String) query.getOutputParameterValue("u_name"));
	        result.put("u_id", (String) query.getOutputParameterValue("u_id"));
	        result.put("result_log", (String) query.getOutputParameterValue("result"));

	        return result;
		
	}

	@SuppressWarnings("unchecked")
    public Map<String, Object> getUserById(String u_id) {
        StoredProcedureQuery query = entityManager
          .createStoredProcedureQuery("sp_user_get_id", User_mod.class);

        query.registerStoredProcedureParameter("u_id", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);

        query.setParameter("u_id", u_id);

       
        boolean hasResultSet = query.execute();

        List<User_mod> user = new ArrayList<>();
        
        if (hasResultSet) {
        	user = query.getResultList();
        }

        String resultMsg = (String) query.getOutputParameterValue("res");

        Map<String, Object> response = new HashMap<>();
        response.put("result", resultMsg);
        response.put("user", user.isEmpty() ? null : user.get(0));
        return response;
    }
	
	@SuppressWarnings("unchecked")
	public String updateUser(String id, String name, String phone, String email, String pass) {

	    StoredProcedureQuery query = entityManager
	            .createStoredProcedureQuery("sp_user_upd");

	    query.registerStoredProcedureParameter("u_id", String.class, ParameterMode.IN);
	    query.registerStoredProcedureParameter("u_name", String.class, ParameterMode.IN);
	    query.registerStoredProcedureParameter("u_phone", String.class, ParameterMode.IN);
	    query.registerStoredProcedureParameter("u_email", String.class, ParameterMode.IN);
	    query.registerStoredProcedureParameter("u_pass", String.class, ParameterMode.IN);
	    query.registerStoredProcedureParameter("idt", String.class, ParameterMode.IN);
	    query.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);

	    query.setParameter("u_id", id);
	    query.setParameter("u_name", name);
	    query.setParameter("u_phone", phone);
	    query.setParameter("u_email", email);
	    query.setParameter("u_pass", pass);

	    // Send current date-time (idt)
	    query.setParameter("idt", java.time.LocalDateTime.now().toString());

	    query.execute();

	    return (String) query.getOutputParameterValue("res");
	}

	 public String delete(String uid) {
	        StoredProcedureQuery query = entityManager
	                .createStoredProcedureQuery("sp_user_del");

	        query.registerStoredProcedureParameter("u_id", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);

	        query.setParameter("u_id", uid);
	        query.execute();

	        String resultMsg = (String) query.getOutputParameterValue("res");

	        return resultMsg;
	    }
}
