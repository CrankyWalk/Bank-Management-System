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
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Loads the signed-in customer's dashboard using account-scoped SQL queries. */
@WebServlet("/account")
public class AccountServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        getServletContext().log("AccountServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountNumber") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String accountNumber = (String) session.getAttribute("accountNumber");
        List<Map<String, Object>> history = new ArrayList<>();
        try (Connection connection = Db.connect()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_number = ?")) {
                statement.setString(1, accountNumber);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        session.invalidate();
                        response.sendRedirect("login.jsp?error=1");
                        return;
                    }
                    request.setAttribute("balance", result.getBigDecimal("balance"));
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT type, amount, created_at FROM transactions "
                    + "WHERE account_number = ? ORDER BY created_at DESC LIMIT 10")) {
                statement.setString(1, accountNumber);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        history.add(Map.of(
                                "type", result.getString("type"),
                                "amount", result.getBigDecimal("amount"),
                                "createdAt", result.getTimestamp("created_at")));
                    }
                }
            }
            request.setAttribute("history", history);
            request.setAttribute("csrfToken", Csrf.token(session));
            response.setHeader("Cache-Control", "no-store");
            request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
        } catch (SQLException exception) {
            getServletContext().log("Unable to load account dashboard", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load account details. Please try again.");
        }
    }

    @Override
    public void destroy() {
        getServletContext().log("AccountServlet destroyed");
    }
}
