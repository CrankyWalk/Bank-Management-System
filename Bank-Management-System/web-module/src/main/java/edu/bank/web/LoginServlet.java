package edu.bank.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Authenticates a demo customer and creates a fresh, time-limited session. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        getServletContext().log("LoginServlet initialized");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession formSession = request.getSession(false);
        if (!Csrf.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Login form expired. Reload and try again.");
            return;
        }
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || password == null || username.isBlank() || password.isBlank()
                || username.length() > 80 || password.length() > 256) {
            response.sendRedirect("login.jsp?error=1");
            return;
        }

        try (Connection connection = Db.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT account_number, password_hash FROM accounts WHERE username = ?")) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (result.next() && PasswordUtil.verify(password.toCharArray(), result.getString("password_hash"))) {
                    if (formSession != null) formSession.invalidate();
                    HttpSession session = request.getSession(true);
                    request.changeSessionId();
                    session.setAttribute("accountNumber", result.getString("account_number"));
                    session.setMaxInactiveInterval(15 * 60);
                    Csrf.token(session);
                    response.sendRedirect("account");
                } else {
                    response.sendRedirect("login.jsp?error=1");
                }
            }
        } catch (Exception exception) {
            getServletContext().log("Login request failed", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to process login.");
        }
    }

    @Override
    public void destroy() {
        getServletContext().log("LoginServlet destroyed");
    }
}
