package com.gestor_clientes.Model;

/**
 * Clase que representa al usuario en el sistema
 */
public class User {

    private String name;
    private Integer id;
    private String userName;
    private String password;
    private UserRol rol;
    private ActionHistory[] actionHistories;

    /**
     * Metodo Constructor encargado de crear instancias de Usuarios en donde se les quiera definir el rol
     * 
     * @param name Nombre
     * @param userName Nombre de Usuario
     * @param password Contraseña
     * @param rol Rol
     * @param id Id
     */
    public User(String name, String userName, String password, UserRol rol, Integer id) {
        this(name, userName, password, id);
        this.rol = rol;
    }

    /**
     * Metodo constructor encargado de crear instancias de Usuarios estandar
     * 
     * @param name
     * @param userName
     * @param password
     * @param id
     */
    public User(String name, String userName, String password, Integer id) {
        this.name = name;
        this.userName = userName;
        this.password = password;
        this.id = id;
        this.rol = UserRol.STANDARD;
        this.actionHistories = new ActionHistory[100];
    }

    // Getters
    public String getName() {
        return name;
    }

    public Integer getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }

    public UserRol getRol() {
        return rol;
    }

    public ActionHistory[] getActionHistories() {
        return actionHistories;
    }

    // Setters
    public void setPassword(String password) {
        this.password = password;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Metodo encargado de registrar eventos de los usurios, la finalidad es que los eventos esten ligados a cada usuario,
     * cada usuario tendra su propio arreglo de eventos
     * 
     * @param description
     */
    public void addHistory(String description){

        var action = new ActionHistory(description);
        for (int i = 0; i < actionHistories.length; i++) {
            if (actionHistories[i] == null){
                actionHistories[i] = action;
                return;
            }
        }
        System.out.println("el log se ha llenado");
    }

    @Override
    public String toString() {
        return String.format("[Name: %s , UserName: %s, Rol: %s, Id: %d]", getName(), getUserName(), getRol(), getId());
    }
}
