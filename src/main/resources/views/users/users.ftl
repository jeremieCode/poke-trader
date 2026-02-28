<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <#if error??>
        <div class="error">An error occurred: ${error}</div>
    <#else>
        <h1>Trainer List</h1>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>First Name Last Name</th>
                    <th>Username</th>
                    <th>Last Login</th>
                    <th>Remaining Upgrades</th>
                </tr>
            </thead>
            <tbody>
                <#list users as user>
                <tr class="data-row">
                    <td><a href="/users/${user.id}">${user.id}</a></td>
                    <td>${user.firstName} ${user.lastName}</td>
                    <td><a href="/users/${user.id}">${user.identifier}</a></td>
                    <td><#if user.lastConnection?string == "1970-01-01">Never logged in<#else>${user.lastConnection?string}</#if></td>
                    <td>${user.nbUpgrades}</td>
                </tr>
                </#list>
            </tbody>
        </table>

        <#if users?size == 0>
            <p>No trainer has registered yet. But that won't last long!</p>
        </#if>
    </#if>
</div>

</body>
</html>
