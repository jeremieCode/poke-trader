<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <h1>Sign Up:</h1>
    <form action="/signin" method="POST">
        <label for="firstname">First Name:</label>
        <input type="text" id="firstname" name="firstname" required>

        <label for="lastname">Last Name:</label>
        <input type="text" id="lastname" name="lastname" required>

        <label for="identifier">Username:</label>
        <input type="text" id="identifier" name="identifier" required>

        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required>

        <input type="submit" value="Sign Up">
    </form>
</div>

</body>
</html>
