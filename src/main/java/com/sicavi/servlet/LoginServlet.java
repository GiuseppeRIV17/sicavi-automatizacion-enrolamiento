package com.sicavi.servlet;

import com.sicavi.dao.UsuarioDAO;
import com.sicavi.modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String login = obtenerPrimerParametro(request, "txtLogin", "login", "usuario", "username", "txtUsuario");
        String password = obtenerPrimerParametro(request, "txtPassword", "password", "clave", "pass");

        HttpSession session = request.getSession(true);

        if (login == null || login.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            session.setAttribute("mensajeError", "Ingresa tu usuario y contraseña.");
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario usuario = usuarioDAO.validarLogin(login.trim(), password.trim());

            if (usuario != null) {
                session.setAttribute("usuario", usuario);
                if (usuario.getRolId() == 1) {
                    response.sendRedirect(request.getContextPath() + "/CorteAdminServlet");
                } else {
                    response.sendRedirect(request.getContextPath() + "/vistas/ooad_panel.jsp");
                }
            } else {
                session.setAttribute("mensajeError", "Credenciales incorrectas o usuario inactivo.");
                response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            }
        } catch (Exception e) {
            session.setAttribute("mensajeError", "Error de conexión con la base de datos: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
        }
    }

    private String obtenerPrimerParametro(HttpServletRequest request, String... nombres) {
        for (String nombre : nombres) {
            String valor = request.getParameter(nombre);
            if (valor != null && !valor.trim().isEmpty()) {
                return valor;
            }
        }
        return null;
    }
}