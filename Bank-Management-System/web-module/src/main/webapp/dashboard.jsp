<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List,java.util.Map,java.math.BigDecimal,java.sql.Timestamp" %>
<%!
    private String html(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    response.setHeader("Cache-Control", "no-store");
    BigDecimal balance = (BigDecimal) request.getAttribute("balance");
    String csrfToken = (String) request.getAttribute("csrfToken");
    List<Map<String, Object>> history = (List<Map<String, Object>>) request.getAttribute("history");
    String accountNumber = (String) session.getAttribute("accountNumber");
    String notice = (String) session.getAttribute("notice");
    session.removeAttribute("notice");
%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My Bank Dashboard</title>
    <style>
        *{box-sizing:border-box}body{margin:0;background:#f2f6fa;color:#172b4d;font-family:Inter,Arial,sans-serif}.top{background:#102a43;color:white;padding:22px max(24px,calc((100% - 1050px)/2));display:flex;justify-content:space-between;align-items:center;gap:16px}.top h1{font-size:21px;margin:0}.top span{color:#bcccdc;font-size:13px}.wrap{max-width:1050px;margin:34px auto;padding:0 22px}.welcome{margin-bottom:24px}.welcome h2{margin:0 0 6px}.welcome p{color:#627d98;margin:0}.balance{background:linear-gradient(120deg,#087e8b,#176b87);color:white;border-radius:16px;padding:26px;margin-bottom:22px;box-shadow:0 12px 30px #087e8b26}.balance small{opacity:.85}.amount{font-size:34px;font-weight:750;margin-top:8px}.panel{background:white;border:1px solid #e4ebf2;border-radius:14px;padding:24px;margin-bottom:22px;box-shadow:0 5px 20px #102a4308}.panel h3{margin:0 0 18px}.formrow{display:flex;gap:12px;flex-wrap:wrap}input{padding:12px;border:1px solid #bcccdc;border-radius:8px;font-size:15px;min-width:220px;flex:1}button,.link{border:0;border-radius:8px;padding:12px 17px;font-weight:650;cursor:pointer;text-decoration:none;font-size:14px}.primary{background:#087e8b;color:white}.secondary{background:#e6f6f7;color:#086972}.danger{background:#fff1f0;color:#a61b1b}.actions{display:flex;gap:10px;flex-wrap:wrap;align-items:center}table{width:100%;border-collapse:collapse}th,td{text-align:left;padding:13px 10px;border-bottom:1px solid #edf2f7;font-size:14px}th{color:#627d98;font-size:12px;text-transform:uppercase;letter-spacing:.05em}.tag{font-size:12px;font-weight:700;padding:5px 9px;border-radius:20px;background:#e3fcef;color:#006644}.withdraw{background:#fff1f0;color:#a61b1b}.notice{padding:13px 16px;background:#e3fcef;color:#006644;border-radius:9px;margin-bottom:20px}.empty{text-align:center;color:#829ab1;padding:28px}.foot{text-align:center;color:#829ab1;font-size:12px;padding:10px 0 28px}@media(max-width:600px){.top{align-items:flex-start;flex-direction:column}.amount{font-size:28px}.panel{padding:17px;overflow-x:auto}.formrow input{min-width:100%}}
    </style>
</head>
<body>
<header class="top"><h1>◈ Northstar Bank</h1><span>Secure customer portal</span></header>
<main class="wrap">
    <div class="welcome"><h2>Your account overview</h2><p>Account ending ···· <%= html(accountNumber.length() > 4 ? accountNumber.substring(accountNumber.length()-4) : accountNumber) %></p></div>
    <% if (notice != null) { %><div class="notice" role="status"><%= html(notice) %></div><% } %>
    <section class="balance"><small>AVAILABLE BALANCE</small><div class="amount">₹ <%= balance == null ? "0.00" : balance.toPlainString() %></div></section>
    <section class="panel"><h3>Quick transaction</h3>
        <form method="post" action="transaction">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="formrow"><input type="number" name="amount" min="0.01" max="1000000" step="0.01" placeholder="Amount in INR" required aria-label="Transaction amount">
                <button class="primary" type="submit" name="type" value="DEPOSIT">＋ Deposit</button>
                <button class="secondary" type="submit" name="type" value="WITHDRAWAL">− Withdraw</button></div>
            <p style="color:#829ab1;font-size:12px;margin-bottom:0">Enter an amount up to ₹10,00,000.00. Transactions are recorded in your account ledger.</p>
        </form>
    </section>
    <section class="panel"><div class="actions" style="justify-content:space-between;margin-bottom:12px"><h3 style="margin:0">Recent transactions</h3><a class="link secondary" href="statement.csv">↓ Export full statement (CSV)</a></div>
        <table><thead><tr><th>Type</th><th>Amount</th><th>Date &amp; time</th></tr></thead><tbody>
        <% if (history == null || history.isEmpty()) { %><tr><td colspan="3" class="empty">No transactions yet. Your activity will appear here.</td></tr><% } else { for (Map<String, Object> item : history) {
            String type = (String) item.get("type"); BigDecimal amount = (BigDecimal) item.get("amount"); Timestamp createdAt = (Timestamp) item.get("createdAt"); %>
            <tr><td><span class="tag <%= "WITHDRAWAL".equals(type) ? "withdraw" : "" %>"><%= html(type) %></span></td><td>₹ <%= amount.toPlainString() %></td><td><%= html(createdAt.toString()) %></td></tr>
        <% } } %>
        </tbody></table>
    </section>
    <div class="actions"><form method="post" action="logout"><input type="hidden" name="csrfToken" value="<%= csrfToken %>"><button class="danger" type="submit">Sign out</button></form></div>
    <p class="foot">Bank Management System · Educational demonstration only · Not for real financial transactions</p>
</main>
</body></html>
