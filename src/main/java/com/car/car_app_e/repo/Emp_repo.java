package com.car.car_app_e.repo;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.car.car_app_e.dto.Emp_insert_dto;
import com.car.car_app_e.model.Emp_mod;

import PS.AES;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

@Repository
public class Emp_repo {

	@PersistenceContext
	private EntityManager  entityManager;
	
	@Autowired
    private JdbcTemplate jdbcTemplate;
	
	public String Emp_insert(String emp_id,String emp_name,
			String emp_phone,String emp_email,
			String emp_pass,String emp_role,String idt) {
		StoredProcedureQuery qurey = entityManager
				.createStoredProcedureQuery("sp_temp_ins")
				.registerStoredProcedureParameter("emp_id", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("emp_name", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("emp_phone", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("emp_email", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("emp_pass", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("emp_role", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("idt", String.class, ParameterMode.IN)
				.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);
		qurey.setParameter("emp_id", emp_id);
		qurey.setParameter("emp_name", emp_name);
		qurey.setParameter("emp_phone", emp_phone);
		qurey.setParameter("emp_email", emp_email);
		qurey.setParameter("emp_pass", emp_pass);
		qurey.setParameter("emp_role", emp_role);
		qurey.setParameter("idt", idt);
		qurey.execute();
		return (String)qurey.getOutputParameterValue("res");
	}
	
	public Map<String,String> Emp_login(String emp_email,
			String emp_pass){
		 StoredProcedureQuery query = entityManager
	                .createStoredProcedureQuery("sp_temp_login")
	                .registerStoredProcedureParameter("emp_email", 
	                		String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("emp_pass", 
	                		String.class, ParameterMode.IN)
	                .registerStoredProcedureParameter("result", 
	                		String.class, ParameterMode.OUT)
	                .registerStoredProcedureParameter("emp_role", 
	                		String.class, ParameterMode.OUT)
	                .registerStoredProcedureParameter("emp_name",
	                		String.class, ParameterMode.OUT);

	        query.setParameter("emp_email", emp_email);
	        query.setParameter("emp_pass", emp_pass);

	        query.execute();
	        
	        Map<String,String> result = new HashMap<String, String>(); 
	        
	        result.put("result", (String) query.getOutputParameterValue("result"));
	        result.put("emp_role", (String) query.getOutputParameterValue("emp_role"));
	        result.put("emp_name", (String) query.getOutputParameterValue("emp_name"));
	        return result;
		
	}
	
	 public Emp_mod getEmpById(String empId, Map<String, Object> outParam) {

	        return jdbcTemplate.execute(
	                con -> {
	                    CallableStatement cs = con.prepareCall("{call sp_user_get_id(?, ?)}");
	                    cs.setString(1, empId);
	                    cs.registerOutParameter(2, Types.VARCHAR);
	                    return cs;
	                },
	                (CallableStatementCallback<Emp_mod>) cs -> {

	                    Emp_mod emp = null;

	                    boolean hasResult = cs.execute();

	                    // FETCH RESULTSET
	                    if (hasResult) {
	                        try (ResultSet rs = cs.getResultSet()) {
	                            if (rs.next()) {
	                                emp = new Emp_mod();
	                                emp.setEmp_id(rs.getString("emp_id"));
	                                emp.setEmp_name(rs.getString("emp_name"));
	                                emp.setEmp_email(rs.getString("emp_email"));
	                                emp.setEmp_phone(rs.getString("emp_phone"));
	                                emp.setEmp_pass(rs.getString("emp_pass"));
	                                emp.setEmp_role(rs.getString("emp_role"));
	                                emp.setIdt(rs.getString("idt"));
	                            }
	                        }
	                    }

	                    // FETCH OUT PARAMETER
	                    outParam.put("res", cs.getString(2));

	                    return emp;
	                });
	    }
	
	 @SuppressWarnings("unchecked")
	public List<Emp_mod> Emp_get_id(String emp_id) {
		
		StoredProcedureQuery query = entityManager
				.createStoredProcedureQuery("sp_tempj_id",Emp_mod.class)
				.registerStoredProcedureParameter("emp_id", String.class, ParameterMode.IN)
				.setParameter("emp_id", emp_id);
		
		return query.getResultList();
	}
	
	
	@SuppressWarnings("unchecked")
	public List<Emp_mod> Emp_admin() {
		return entityManager
				.createNativeQuery("SELECT * FROM tbl_emp WHERE emp_role = 'admin'",Emp_mod.class)
				.getResultList();
	}
	
	
	@SuppressWarnings("unchecked")
	public List<Emp_mod> Emp_all() {
	 StoredProcedureQuery query = entityManager
				.createStoredProcedureQuery("sp_temp_all",Emp_mod.class);
			
				return	query.getResultList();
	}
	
	public String Emp_update(Emp_insert_dto dto) {
		
		StoredProcedureQuery qurey = entityManager
				.createStoredProcedureQuery("sp_temp_upd");
				
				
		 String role;
	        if (dto.getEmp_email().endsWith(".a@kaashi.com")) {
	            role = "admin";
	        } else if (dto.getEmp_email().endsWith(".e@kaashi.com")) {
	            role = "employee";
	        } else {
	        	throw new IllegalArgumentException(		
	     "❌ Invalid email domain. Use -a@kas.com (admin) or -e@kas.com (employee).");
	        }
	        
	        String epass = AES.encrypt(dto.getEmp_pass());
	        
	        String idt = LocalDateTime.now()
	           .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"));
				
				
		qurey.registerStoredProcedureParameter("emp_id", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("emp_name", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("emp_phone", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("emp_email", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("emp_pass", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("emp_role", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("idt", String.class, ParameterMode.IN);
		qurey.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);
		
		qurey.setParameter("emp_id", dto.getEmp_id());
		qurey.setParameter("emp_name", dto.getEmp_name());
		qurey.setParameter("emp_phone", dto.getEmp_phone());
		qurey.setParameter("emp_email", dto.getEmp_email());
		qurey.setParameter("emp_pass", epass);
		qurey.setParameter("emp_role", role);
		qurey.setParameter("idt", idt);
		
		qurey.execute();
		return (String)qurey.getOutputParameterValue("res");
	}
	
	 public String Emp_delete(String emp_id) {
	        StoredProcedureQuery query = entityManager
	                .createStoredProcedureQuery("sp_temp_del");

	        query.registerStoredProcedureParameter("emp_id", String.class, ParameterMode.IN);
	        query.registerStoredProcedureParameter("res", String.class, ParameterMode.OUT);

	        query.setParameter("emp_id", emp_id);

	        query.execute();
	        return (String) query.getOutputParameterValue("res");
	    }
	
}
