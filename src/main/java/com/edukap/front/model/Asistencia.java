package com.edukap.front.model;

import java.time.LocalDate;

public class Asistencia {

    private int id;
    private Alumno alumno;
    private LocalDate fecha;
    private boolean asistio;
    
	public Asistencia() {
		super();
	}

	
	
	public Asistencia(int id, Alumno alumno, LocalDate fecha, boolean asistio) {
		super();
		this.id = id;
		this.alumno = alumno;
		this.fecha = fecha;
		this.asistio = asistio;
	}



	public Asistencia(int id) {
		super();
		this.id = id;
	}



	public Asistencia(Alumno alumno, LocalDate fecha, boolean asistio) {
		super();
		this.alumno = alumno;
		this.fecha = fecha;
		this.asistio = asistio;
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
	 * @return the alumno
	 */
	public Alumno getAlumno() {
		return alumno;
	}



	/**
	 * @param alumno the alumno to set
	 */
	public void setAlumno(Alumno alumno) {
		this.alumno = alumno;
	}



	/**
	 * @return the fecha
	 */
	public LocalDate getFecha() {
		return fecha;
	}



	/**
	 * @param fecha the fecha to set
	 */
	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}



	/**
	 * @return the asistio
	 */
	public boolean isAsistio() {
		return asistio;
	}



	/**
	 * @param asistio the asistio to set
	 */
	public void setAsistio(boolean asistio) {
		this.asistio = asistio;
	}

    
    
	
}
