<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <h1>Login:</h1>

    <#if error??>
        <div class="error">${error}</div>
    </#if>

    <form action="/login" method="POST">
        <label for="identifier">Username:</label>
        <input type="text" id="identifier" name="identifier" required><br>

        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required><br>

        <input type="submit" value="Log in">
    </form>
</div>

</body>
</html>
