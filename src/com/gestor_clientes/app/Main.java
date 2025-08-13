package com.gestor_clientes.app;

import java.util.Scanner;

import com.gestor_clientes.Model.User;
import com.gestor_clientes.Model.UserRol;
import com.gestor_clientes.Services.UserService;

public class Main {
    public static Scanner scanner = new Scanner(System.in);
    // Se crea una variable estatica para guardar el usuario actual en el sistema
    public static User currentUser = new User("Julian Guarnizo", "juligupa", "Milulu12.", UserRol.ADMIN, 1005910900);

    public static void main(String[] args) throws Exception {
        var userService = new UserService();

        System.out.println("----------- SISTEMA DE GESTION DE USUARIOS --------------");
        if (currentUser.getRol() == UserRol.ADMIN) {
            adminMenu(userService);
        } else {
            standardMenu(userService);
        }
    }

    /**
     * Metodo encargado de la visualizacion del menu para los usuarios administradores
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void adminMenu(UserService userService) {
        var option = 0;
        do {
            System.out.println("""
                        Seleccione la opcion que desee
                        1. Crear un Usuario
                        2. Actualizar Usuario
                        3. Buscar un Usuario por su Nombre de Usuario
                        4. Eliminar Usuario
                        5. Consultar log de un usuario
                        6. Login
                        7. ver lista de Usuarios
                        8. Salir
                    """);
            option = scanner.nextInt();

            switch (option) {
                case 1:
                    createUser(userService);
                    break;

                case 2:
                    updateUser(userService);
                    break;

                case 3:
                    searchUser(userService);
                    break;

                case 4:
                    deleteUser(userService);
                    break;

                case 5:
                    selectActionHistoryUser(userService);
                    break;

                case 6:
                    login(userService);
                    break;

                case 7:
                    userService.getUsers();
                    break;

                case 8:
                    return;

                default:
                    System.out.println("La opcion no es correcta");
                    break;
            }
        } while (true);
    }

    /**
     * Metodo encargado de la visualizacion del menu para los usuarios que no son administradores
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void standardMenu(UserService userService) {
        var option = 0;
        do {

            System.out.println("""
                        Seleccione la opcion que desee
                        1. Buscar un Usuario por su Nombre de Usuario
                        2. Actualizar Usuario
                        3. Login
                        4. Consultar Log del Usuario
                        5. Salir
                    """);
            option = scanner.nextInt();

            switch (option) {
                case 1:
                    searchUser(userService);
                    break;

                case 2:
                    updateUser(userService);
                    break;

                case 3:
                    login(userService);
                    break;

                case 4:
                    selectActionHistoryUser(userService);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("La opcion no es correcta");
                    break;
            }
        } while (true);
    }

    /**
     * Metodo que se encarga del registro de nuevos usuarios en el sistema
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void createUser(UserService userService) {
        System.out.println("----- Registro Usuario -----");
        scanner.nextLine();
        System.out.print("Ingresa el nombre: ");
        var name = scanner.nextLine();
        System.out.print("Ingresa el ID(cedula): ");
        var id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Ingresa un nombre de usuario: ");
        var userName = scanner.nextLine();
        System.out.print("Ingresa una contraseña: ");
        var password = scanner.nextLine();
        var rol = 0;
        do {
            System.out.println("""
                        Seleccione el Rol a asignar:
                            1. Administrador
                            2. Estandar
                    """);
            rol = scanner.nextInt();
        } while (rol != 1 && rol != 2);

        var userCreate = new User(name, userName, password, (rol == 1) ? UserRol.ADMIN : UserRol.STANDARD, id);
        if (userService.createUser(currentUser, userCreate)) {
            System.out.println("El usuario fue creado con exito");
        }
    }

    /**
     * Metodo encargado de buscar un usuario por su nombre de usuario
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void searchUser(UserService userService) {
        System.out.println("-------------- Busqueda de Usuario --------------");
        scanner.nextLine();

        System.out.print("Buscar Usuario por el Nombre de usuario: ");
        var userName = scanner.nextLine();

        // validamos que el usuario que esta usando el sistema tenga los permisos para consultar otros usuarios
        if (currentUser.getRol().equals(UserRol.STANDARD) && !currentUser.getUserName().equals(userName)) {
            System.out.println("No tiene permisos para consultar informacion de otros usuarios");
            return;
        }

        var searchUser = userService.searchUserByUserName(userName);
        if (searchUser == null) {
            System.out.println("Este usuario no existe");
            return;
        }

        System.out.println(searchUser);
        searchUser.addHistory(String.format("El usuario %s fue consultado", searchUser.getName()));
    }

    /**
     * Metodo encargado de manejar la actualizacion de un usuario, llamando al metodo de negocio del servicio
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void updateUser(UserService userService) {
        System.out.println("----- Actualizacion Usuario -----");
        scanner.nextLine();
        System.out.print("Ingresa el nombre de usuario a actualizar: ");

        // Se valida que el usuario a actualizar exista
        var userSearch = userService.searchUserByUserName(scanner.nextLine());
        if (userSearch == null) {
            System.out.println("El usuario ingresado no existe");
            return;
        }

        // se piden los datos a actualizar del usuario, tambien se valida de que para cambiar la contraseña escriba la contraseña actual
        System.out.print("Ingresa el nombre completo: ");
        userSearch.setName(scanner.nextLine());
        System.out.print("Ingresa la contraseña actual: ");
        String oldPassword = scanner.nextLine();

        // validamos que la contraseña actual ingresada sea la correcta
        if (!userSearch.getPassword().equals(oldPassword)) {
            System.out.println("La contraseña actual no es correcta");
            return;
        }

        System.out.print("Ingresa una contraseña nueva: ");
        userSearch.setPassword(scanner.nextLine());

        if (userService.updateUser(currentUser, userSearch)) {
            System.out.printf("El usuario %s fue actualizado con exito", userSearch.getUserName());
        }
    }

    /**
     * Metodo encargado de manejar la eliminacion de un usuario, llamando al metodo de negocio del servicio
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void deleteUser(UserService userService) {
        System.out.println("----- Eliminacion de Usuario -----");
        scanner.nextLine();
        System.out.println("Dijite el nombre del usuario a eliminar: ");

        var searchUser = userService.searchUserByUserName(scanner.nextLine());
        if (searchUser == null) {
            System.out.println("El usuario no existe");
            return;
        }

        if (userService.deleteUser(currentUser, searchUser.getId())) {
            System.out.println("El usuario fue eliminado con exito");
            return;
        }
        System.out.println("El usuario no pudo ser eliminado");
    }

    /**
     * Metodo encargado de mostrar el historial de eventos de un usuario, llama al metodo de negocio encontrado en el servicio
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void selectActionHistoryUser(UserService userService) {
        System.out.println("----- Consulta del Log Usuario -----");
        scanner.nextLine();
        System.out.println("Dijite el nombre del usuario al que desea consultar su log: ");

        var actionHistories = userService.displayActionHistory(currentUser, scanner.nextLine());
        if (actionHistories == null) {
            return;
        }

        for (int i = 0; i < actionHistories.length; i++) {
            if (actionHistories[i] != null) {
                System.out.println(actionHistories[i]);
            }
        }
    }

    /**
     * Metodo que se encarga de manejar el inicio de sesion del usuario y llama al metodo del servicio
     * 
     * @param userService Instancia de la clase User Service en donde se encuentran los metodos de negocio
     */
    public static void login(UserService userService) {
        System.out.println("----- Inicio de Sesion -----");
        scanner.nextLine();

        System.out.println("Ingresa el nombre de usuario: ");
        var userName = scanner.nextLine();
        System.out.println("Ingresa una contraseña: ");
        var password = scanner.nextLine();

        var userLogin = userService.login(userName, password);
        if (userLogin == null) {
            System.out.println("Ocurrio un error al intentar loguearse");
            return;
        }
        // Al iniciar sesion exitosamente el usuario actual del sistema sera cambiado
        currentUser = userLogin;

        if (currentUser.getRol() == UserRol.ADMIN) {
            adminMenu(userService);
        } else {
            standardMenu(userService);
        }
    }
}
