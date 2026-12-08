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

/** Exports only the current customer's transaction history as a CSV file. */
@WebServlet("/statement.csv")
public class StatementExportServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        getServletContext().log("StatementExportServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountNumber") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        String account = (String) session.getAttribute("accountNumber");
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=bank-statement.csv");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().println("Transaction Type,Amount,Date");
        try (Connection connection = Db.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT type, amount, created_at FROM transactions "
                     + "WHERE account_number = ? ORDER BY created_at DESC")) {
            statement.setString(1, account);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    response.getWriter().printf("%s,%s,%s%n", csv(result.getString("type")),
                            csv(result.getBigDecimal("amount").toPlainString()),
                            csv(result.getTimestamp("created_at").toString()));
                }
            }
        } catch (Exception exception) {
            getServletContext().log("Statement export failed", exception);
            if (!response.isCommitted()) response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to export statement.");
        }
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @Override
    public void destroy() {
        getServletContext().log("StatementExportServlet destroyed");
    }
}
