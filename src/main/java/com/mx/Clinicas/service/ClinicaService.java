package com.mx.Clinicas.service;

import java.util.HashMap;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.mx.Clinicas.dao.ClinicaDao;
import com.mx.Clinicas.dto.MedicoModel;
import com.mx.Clinicas.dto.PacienteModel;
import com.mx.Clinicas.dto.Respuesta;
import com.mx.Clinicas.entidad.Clinica;
import com.mx.Clinicas.openFeing.FeingMedicos;
import com.mx.Clinicas.openFeing.FeingPacientes;

@Service
public class ClinicaService {
	private ClinicaDao clinicaDao;
	private FeingMedicos feingMedicos;
	private FeingPacientes feingPacientes;
	
	public ClinicaService(ClinicaDao dao,FeingMedicos feingMedicos,FeingPacientes feingPacientes) {
	    clinicaDao = dao;
	    this.feingMedicos = feingMedicos;
	    this.feingPacientes = feingPacientes;
	}
	
	public ResponseEntity<List<Clinica>> listar(){
	    if(clinicaDao.findAll().isEmpty()) {
	        return ResponseEntity.noContent().build();
	    }
	    return ResponseEntity.ok(clinicaDao.findAll());
	}
	
	public Respuesta guardar(Clinica clinica) {
	    Respuesta rs = new Respuesta();
	    if(clinicaDao.existsById(clinica.getNumero())) {
	    	rs.setMensaje("La clinica no se agrego por que su numero ya existe");
	    	rs.setSuccess(false);
	    	rs.setObj(clinica.getNumero());
	    	return rs;
	    }
	    for(Clinica c: clinicaDao.findAll()) {
	        if(clinica.getNombre().equalsIgnoreCase(c.getNombre())) {
	            rs.setMensaje("La clinica no se agrego por que su nombre ya existe");
	            rs.setSuccess(false);
	            rs.setObj(c);
	            return rs;
	        }
	    }
	    clinicaDao.save(clinica);
	    rs.setMensaje("La clinica ha sido agregada a la base de datos");
	    rs.setSuccess(true);
	    rs.setObj(clinica);
	    return rs;
	}
	
	public Respuesta editar(Clinica clinica) {
	    Respuesta rs = new Respuesta();
	    if(clinicaDao.existsById(clinica.getNumero())) {
	        for(Clinica c:clinicaDao.findAll()) {
	            if(clinica.getNumero() != c.getNumero() && clinica.getNombre().equalsIgnoreCase(c.getNombre())) {
	                rs.setMensaje("La clinica no se edito por que su nombre ya existe");
	                rs.setSuccess(false);
	                rs.setObj(c);
	                return rs;
	            }	
	        }
	        clinicaDao.save(clinica);
	        rs.setMensaje("La clinica ha sido editada");
	        rs.setSuccess(true);
	        rs.setObj(clinica);
	        return rs;
	    }
	    rs.setMensaje("La clinica que tratas de editar no existe");
	    rs.setSuccess(false);
	    rs.setObj(clinica.getNumero());
	    return rs;
	}
	
	public Respuesta eliminar(Clinica clinica) {
		Respuesta rs = new Respuesta();
		if(clinicaDao.existsById(clinica.getNumero())) {
		    List<PacienteModel>pacientes = feingPacientes.buscarPacientes(clinica.getNumero());
		    if(pacientes != null) {
		        rs.setMensaje("La clinica no se puede eliminar por que tiene pacientes");
		        rs.setSuccess(false);
		        rs.setObj(pacientes);
		        return rs;
		    }
		    List<MedicoModel>medicos = feingMedicos.buscarMedicos(clinica.getNumero());
		    if(medicos != null) {
		        rs.setMensaje("La clinica no se elimino por que tiene medicos");
		        rs.setSuccess(false);
		        rs.setObj(medicos);
		        return rs;
		    }
		    rs.setObj(clinicaDao.findById(clinica.getNumero()));
		    clinicaDao.delete(clinica);
		    rs.setMensaje("La clinica ha sido eliminada");
		    rs.setSuccess(true);
		    return rs;
		}
		rs.setMensaje("La clinica que tratas de eliminar no existe");
		rs.setSuccess(false);
		rs.setObj(clinica.getNumero());
	    return rs;
	}
	
	public ResponseEntity<Clinica> buscar(long id){
	    Clinica clinica = clinicaDao.findById(id).orElse(null);
	    if(clinica == null) {
	        return ResponseEntity.noContent().build();
	    }
	    return ResponseEntity.ok(clinica);
	}
	
	public ResponseEntity<List<MedicoModel>>buscarMedicos(long id){
	    List<MedicoModel>medicos = feingMedicos.buscarMedicos(id);
	    if(medicos == null) {
	        return ResponseEntity.noContent().build();
	    }
	    return ResponseEntity.ok(medicos);
	}
	
	public ResponseEntity<List<PacienteModel>>buscarPacientes(long id){
	    List<PacienteModel>pacientes = feingPacientes.buscarPacientes(id);
	    if(pacientes == null){
	        return ResponseEntity.noContent().build();	
	    }
	    return ResponseEntity.ok(pacientes);
	}
	
	public ResponseEntity<HashMap<String, Object>>mostrarTodo(long id){
		HashMap<String, Object>datos = new HashMap<>();
		List<PacienteModel> pacientes = feingPacientes.buscarPacientes(id);
		if(pacientes != null) {
		    datos.put("Pacientes", pacientes);
		}
		List<MedicoModel>medicos = feingMedicos.buscarMedicos(id);
		if(medicos != null) {
		    datos.put("Medicos", medicos);
		}
		if(datos.isEmpty()) {
		    return ResponseEntity.noContent().build();	
		}
		return ResponseEntity.ok(datos);
		
	}
}
