package com.edukap.front.model;

public class Curso {
	
	private int id;
	private String nombre;
	private String etapa;
	 
	 
	public Curso() {
		super();
	}


	public Curso(int id, String nombre, String etapa) {
		super();
		this.id = id;
		this.nombre = nombre;
		this.etapa = etapa;
	}


	public Curso(String nombre, String etapa) {
		super();
		this.nombre = nombre;
		this.etapa = etapa;
	}


	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}


	/**
	 * @param id the id to set
	 */
	public void setId(int id) {
		this.id = id;
	}


	/**
	 * @return the nombre
	 */
	public String getNombre() {
		return nombre;
	}


	/**
	 * @param nombre the nombre to set
	 */
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	/**
	 * @return the etapa
	 */
	public String getEtapa() {
		return etapa;
	}


	/**
	 * @param etapa the etapa to set
	 */
	public void setEtapa(String etapa) {
		this.etapa = etapa;
	}
	 
	public String getNombreCompleto(){
	    return nombre + " - " + etapa;
	
	} 
	
	
	
	@Override
	public String toString(){
	    return getNombreCompleto();
	}	 
}
