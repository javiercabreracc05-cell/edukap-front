package com.edukap.front.model;

public class AlumnoTabla {

	
	 private String alumno;
	 private String curso;
	 private String asignaturas;
	 private double media;
	 private String asistencia;
	 
	 
	public AlumnoTabla(String alumno, String curso, String asignaturas, double media, String asistencia) {
		super();
		this.alumno = alumno;
		this.curso = curso;
		this.asignaturas = asignaturas;
		this.media = media;
		this.asistencia = asistencia;
	}


	/**
	 * @return the alumno
	 */
	public String getAlumno() {
		return alumno;
	}


	/**
	 * @param alumno the alumno to set
	 */
	public void setAlumno(String alumno) {
		this.alumno = alumno;
	}


	/**
	 * @return the curso
	 */
	public String getCurso() {
		return curso;
	}


	/**
	 * @param curso the curso to set
	 */
	public void setCurso(String curso) {
		this.curso = curso;
	}


	/**
	 * @return the asignaturas
	 */
	public String getAsignaturas() {
		return asignaturas;
	}


	/**
	 * @param asignaturas the asignaturas to set
	 */
	public void setAsignaturas(String asignaturas) {
		this.asignaturas = asignaturas;
	}


	/**
	 * @return the media
	 */
	public double getMedia() {
		return media;
	}


	/**
	 * @param media the media to set
	 */
	public void setMedia(double media) {
		this.media = media;
	}


	/**
	 * @return the asistencia
	 */
	public String getAsistencia() {
		return asistencia;
	}


	/**
	 * @param asistencia the asistencia to set
	 */
	public void setAsistencia(String asistencia) {
		this.asistencia = asistencia;
	}
	 
	 
	 
}
