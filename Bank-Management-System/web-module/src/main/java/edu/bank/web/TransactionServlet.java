package edu.bank.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Processes deposits and withdrawals atomically and records a ledger entry. */
@WebServlet("/transaction")
public class TransactionServlet extends HttpServlet {
    private static final BigDecimal MAX_TRANSACTION = new BigDecimal("1000000.00");

    @Override
    public void init() throws ServletException {
        getServletContext().log("TransactionServlet initialized");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountNumber") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        if (!Csrf.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Your form expired. Reload the account page.");
            return;
        }

        String account = (String) session.getAttribute("accountNumber");
        String type = request.getParameter("type");
        try {
            String rawAmount = request.getParameter("amount");
            if (rawAmount == null || rawAmount.length() > 18) throw new IllegalArgumentException();
            BigDecimal amount = new BigDecimal(rawAmount).setScale(2, RoundingMode.UNNECESSARY);
            if (amount.signum() <= 0 || amount.compareTo(MAX_TRANSACTION) > 0
                    || (!"DEPOSIT".equals(type) && !"WITHDRAWAL".equals(type))) {
                throw new IllegalArgumentException();
            }
            transact(account, type, amount);
            session.setAttribute("notice", type.equals("DEPOSIT")
                    ? "Deposit completed successfully." : "Withdrawal completed successfully.");
            response.sendRedirect("account");
        } catch (ArithmeticException | IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Enter an amount with up to two decimal places, greater than zero and no more than ₹10,00,000.");
        } catch (SQLException exception) {
            if ("Insufficient balance".equals(exception.getMessage())) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Insufficient balance.");
            } else {
                getServletContext().log("Transaction failed", exception);
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Transaction could not be completed. No changes were saved.");
            }
        }
    }

    private void transact(String account, String type, BigDecimal amount) throws SQLException {
        try (Connection connection = Db.connect()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal delta = amount;
                if ("WITHDRAWAL".equals(type)) {
                    try (PreparedStatement check = connection.prepareStatement(
                            "SELECT balance FROM accounts WHERE account_number = ? FOR UPDATE")) {
                        check.setString(1, account);
                        try (ResultSet result = check.executeQuery()) {
                            if (!result.next()) throw new SQLException("Account not found");
                            if (result.getBigDecimal("balance").compareTo(amount) < 0)
                                throw new SQLException("Insufficient balance");
                        }
                    }
                    delta = amount.negate();
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_number = ?")) {
                    update.setBigDecimal(1, delta);
                    update.setString(2, account);
                    if (update.executeUpdate() != 1) throw new SQLException("Account not found");
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO transactions(account_number, type, amount) VALUES (?, ?, ?)")) {
                    insert.setString(1, account);
                    insert.setString(2, type);
                    insert.setBigDecimal(3, amount);
                    insert.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    @Override
    public void destroy() {
        getServletContext().log("TransactionServlet destroyed");
    }
}
