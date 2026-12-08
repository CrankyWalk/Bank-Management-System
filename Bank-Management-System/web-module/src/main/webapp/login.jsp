<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="edu.bank.web.Csrf" %>
<%
    response.setHeader("Cache-Control", "no-store");
    String csrfToken = Csrf.token(session);
%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Secure Bank Login</title>
    <style>
        *{box-sizing:border-box}body{font-family:Inter,Arial,sans-serif;background:linear-gradient(135deg,#102a43,#176b87);min-height:100vh;margin:0;display:grid;place-items:center;padding:24px;color:#172b4d}
        .card{background:#fff;width:min(100%,410px);padding:38px;border-radius:18px;box-shadow:0 24px 70px #061a2b66}h1{margin:0 0 8px;font-size:28px}.muted{color:#627d98;margin:0 0 26px}label{display:block;font-weight:600;margin:18px 0 7px}input{width:100%;padding:13px;border:1px solid #bcccdc;border-radius:8px;font-size:15px}button{width:100%;padding:14px;margin-top:24px;border:0;border-radius:8px;background:#087e8b;color:white;font-weight:700;font-size:15px;cursor:pointer}button:hover{background:#066773}.alert{padding:12px;border-radius:8px;background:#fff1f0;color:#a61b1b}.success{padding:12px;border-radius:8px;background:#e3fcef;color:#006644}.foot{font-size:12px;color:#829ab1;margin-top:22px;text-align:center}
    </style>
</head>
<body>
<form class="card" method="post" action="login">
    <h1>Welcome back</h1><p class="muted">Sign in to your Bank Management account.</p>
    <% if ("1".equals(request.getParameter("error"))) { %><p class="alert" role="alert">Invalid username or password. Please try again.</p><% } %>
    <% if ("1".equals(request.getParameter("logout"))) { %><p class="success">You have been securely signed out.</p><% } %>
    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
    <label for="username">Username</label><input id="username" name="username" maxlength="80" required autocomplete="username">
    <label for="password">Password</label><input id="password" type="password" name="password" maxlength="256" required autocomplete="current-password">
    <button type="submit">Sign in securely</button>
    <p class="foot">Academic demonstration · Do not use real banking credentials</p>
</form>
</body></html>
