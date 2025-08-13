package com.gestor_clientes.Model;

/** 
 * Clase que representa Un evento en el sistema
 */
public class ActionHistory {
    private String description;
    private long time;

    /**
     * Contructor encargado de crear instancias de Action History
     * 
     * @param description
     */
    public ActionHistory(String description) {
        this.description = description;
        this.time = System.currentTimeMillis();
    }

    // Getters
    public String getDescription() {
        return description;
    }

    public long getTime() {
        return time;
    }

    @Override
    public String toString() {
        return "[" + time + "] " + description;
    }
}
