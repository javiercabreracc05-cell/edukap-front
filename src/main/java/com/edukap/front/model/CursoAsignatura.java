package com.edukap.front.model;

public class CursoAsignatura {

	private int id;
    private Curso curso;
    private Asignatura asignatura;
    
    
	public CursoAsignatura() {
		super();
	}


	public CursoAsignatura(int id, Curso curso, Asignatura asignatura) {
		super();
		this.id = id;
		this.curso = curso;
		this.asignatura = asignatura;
	}


	public CursoAsignatura(Curso curso, Asignatura asignatura) {
		super();
		this.curso = curso;
		this.asignatura = asignatura;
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
	 * @return the curso
	 */
	public Curso getCurso() {
		return curso;
	}


	/**
	 * @param curso the curso to set
	 */
	public void setCurso(Curso curso) {
		this.curso = curso;
	}


	/**
	 * @return the asignatura
	 */
	public Asignatura getAsignatura() {
		return asignatura;
	}


	/**
	 * @param asignatura the asignatura to set
	 */
	public void setAsignatura(Asignatura asignatura) {
		this.asignatura = asignatura;
	}
    
    
    @Override
    public String toString(){
        return curso + "-" + asignatura;
    
    }
	
}
