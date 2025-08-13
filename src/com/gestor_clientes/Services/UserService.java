package com.gestor_clientes.Services;

import com.gestor_clientes.Model.ActionHistory;
import com.gestor_clientes.Model.User;
import com.gestor_clientes.Model.UserRol;

/**
 * Clase de servicio que se encarga de realizar todas las operaciones relacionadas con el usuario
 */
public class UserService {

    // Arreglos de los usuarios, este arreglo representara nuestra persistencia simulada en los datos de los usuarios
    private User[] users = new User[50];

    /**
     * Metodo que se encarga de Registrar un usuario
     * 
     * @param userCreator Usuario que se encuentra Manejando el sistema
     * @param user        Usuario a registrar
     * @return Valor booleano que representa si el registro tuvo exito o no
     */
    public boolean createUser(User userCreator, User user) {

        // Se valida que el usuario que esta usando el sistema tenga permisos para crear
        // usuarios
        if (userCreator.getRol() != UserRol.ADMIN) {
            System.out.printf("El usuario %s no tiene Permisos para crear Usuarios.%n", userCreator.getUserName());
            return false;
        }

        // Se valida que la informacion ingresada para el usuario este completa
        if (user.getName() == null || user.getUserName() == null || user.getPassword() == null) {
            System.out.printf("Debe ingresar la informacion completa del usuario a registrar.%n");
            return false;
        }

        // se valida que el usuario a crear no exista por el nombre de usuario
        if (searchUserByUserName(user.getUserName()) != null) {
            System.out.printf("El usuario con nombre de usuario: %s ya existe en el sistema%n", user.getUserName());
            return false;
        }

        // se valida que el usuario a crear no exista por el id ya que este es unico
        if (searchUserById(user.getId()) != null) {
            System.out.printf("El usuario con id de usuario: %d ya existe en el sistema%n", user.getId());
            return false;
        }

        // Se agrega el usuario recibido en el arreglo de usuarios creado
        for (int i = 0; i < users.length; i++) {
            if (users[i] == null) {
                users[i] = user;
                users[i].addHistory(
                        String.format("El usuario %s registro al usuario %s", userCreator.getName(), user.getName()));
                return true;
            }
        }
        System.out.println("Ya no se pueden crear mas uaurios por el momento");
        return false;
    }

    /**
     * Metodo que se encarga de buscar un usuario por su nombre de usuario
     * 
     * @param userName Nombre de Usuario
     * @return Retorna el usuario encontrado
     */
    public User searchUserByUserName(String userName) {

        if (userName == null || userName.isBlank()) {
            System.out.println("El parametro de busqueda no puede ser nulo ni estar vacio\n");
            return null;
        }

        // Se rreocrre el arreglo de usuarios para buscar el usuario que coincida con el
        // nombre de usuario ingresado
        for (int i = 0; i < users.length; i++) {
            if (users[i] != null && users[i].getUserName().equals(userName)) {
                return users[i];
            }
        }
        // Retornamos null ya que despues de rrecorrer el arreglo de usuarios no fue
        // encontrado el usuario buscado
        return null;
    }

    /**
     * Metodo que se encarga de buscar un usuario por su Id
     * 
     * @param id Id del usuario
     * @return Retorna el usuario encontrado
     */
    public User searchUserById(int id) {
        if (id == 0) {
            System.out.println("El parametro de busqueda no puede ser 0");
            return null;
        }

        for (int i = 0; i < users.length; i++) {
            if (users[i] != null && users[i].getId() == id) {
                return users[i];
            }
        }
        return null;
    }

    /**
     * Metodo que se encarga de actualizar un usuario
     * 
     * @param userAdmin Usuario que se encuentra manejando el sistema
     * @param user      Usuario a actualizar
     * @return Valor booleano que representa si la actualizacion tuvo exito o no
     */
    public boolean updateUser(User userAdmin, User user) {
        if (userAdmin.getRol() != UserRol.ADMIN && !userAdmin.getUserName().equals(user.getUserName())) {
            System.out.printf("El usuario %s no tiene Permisos para actualizar otros usuarios.%n",
                    userAdmin.getUserName());
            return false;
        }

        for (int i = 0; i < users.length; i++) {
            if (users[i] != null && users[i].getUserName().equals(user.getUserName())) {
                users[i].setName(user.getName());
                users[i].setPassword(user.getPassword());
                users[i].addHistory(String.format("El usuario %s fue actualizado con exito", user.getUserName()));
                return true;
            }
        }
        System.out.printf("No es posible actualizar el usuario %s , porque no existe%n", user.getUserName());
        return false;
    }

    /**
     * Metodo que se encarga de eliminar un usuario por su Id
     * 
     * @param userAdmin Usuario que se encuentra manejando el sistema
     * @param id        Id del usuario a eliminar
     * @return Valor booleano que representa si la eliminacion tuvo exito o no
     */
    public boolean deleteUser(User userAdmin, int id) {

        // Se valida si el usuario que maneja el sistema tiene permisos o no para
        // eliminar usuarios
        if (userAdmin.getRol() != UserRol.ADMIN) {
            System.out.printf("El usuario %s no tiene Permisos para eliminar Usuarios.%n", userAdmin.getUserName());
            return false;
        }

        if (id == 0) {
            System.out.println("El id del usuario no puede ser nulo ni 0");
            return false;
        }

        for (int i = 0; i < users.length; i++) {
            if (users[i] != null && users[i].getId() == id) {
                users[i].addHistory(String.format("El usuario %s fue eliminado con exito por el usuario %s%n",
                        users[i].getUserName(), userAdmin.getUserName()));
                users[i] = null;
                return true;
            }
        }
        System.out.println("El usuario a eliminar no existe");
        return false;
    }

    /**
     * Metodo que se encarga de retornar la lista de todos los eventos que ha tenido
     * el usuario en el sistema
     * 
     * @param userQuestion Usuario que maneja el sistema
     * @param userName     Nombre del usuario a consultar su historial de actividad
     *                     en el sistema
     * @return Retorna un arreglo con todos los eventos del usuario
     */
    public ActionHistory[] displayActionHistory(User userQuestion, String userName) {

        // Se validan permisos para asegurar que solo los usuarios ADMIN puedan
        // consultar el historial de otros usuarios
        if (userQuestion.getRol().equals(UserRol.STANDARD) && !userQuestion.getUserName().equals(userName)) {
            System.out.println(
                    "El usuario no tiene permisos para ver el historial de actividad de otros usuarios solo el propio");
            return null;
        }

        var userSearch = searchUserByUserName(userName);
        if (userSearch == null) {
            System.out.println("El usuario no existe");
            return null;
        }

        return userSearch.getActionHistories();
    }

    /**
     * Metodo que se encarga del login para el sistema y brindar acceso al mismo
     * 
     * @param userName Nombre de usuario
     * @param password Contraseña
     * @return Retorna el usuario que inicio sesion
     */
    public User login(String userName, String password) {

        // Se busca el usuario por el nombre de usuario para comprobar que exista
        var userSearch = searchUserByUserName(userName);
        if (userSearch == null) {
            System.out.printf("El usuario con nombre de usuario %s no existe%n", userName);
            return null;
        }

        // Validamos que las credenciales ingresadas correspondan al usuario existente
        if (userSearch.getUserName().equals(userName) && userSearch.getPassword().equals(password)) {
            System.out.println("Ingreso al sistema exitosamente");
            System.out.println("-------- Informacion del Usuario -----------\n");
            System.out.printf("""
                        Name: %s
                        User Name: %s
                        Rol: %s
                    """, userSearch.getName(), userSearch.getUserName(), userSearch.getRol());

            // despues de validar las credenciales registramos el evento para este usuario
            userSearch.addHistory(String.format("El usuario %s inicio sesion con exito %n",
                    userSearch.getUserName()));
            return userSearch;
        }

        System.out.println("Las credenciales son incorrectas por favor intente nuevamente");
        return null;
    }

    /**
     * Metodo que se encarga de imprimir en pantalla la lista de todos los usuarios registrados en el sistema
     */
    public void getUsers() {
        for (int i = 0; i < users.length; i++) {
            if (users[i] != null) {
                System.out.println(users[i]);
            }
        }
    }
}
