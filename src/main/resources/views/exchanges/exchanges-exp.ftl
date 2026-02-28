<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <#if error??>
        <div class="error">An error occurred: ${error}</div>
    <#else>
        <h1>List of exchanges where trainer ${exp.identifier} is the sender</h1>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Sender Pokemon</th>
                    <th>Recipient Pokemon</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <#list exchanges as exchange>
                <tr class="data-row">
                    <td><a href="/exchanges/${exchange.id}">${exchange.id}</a></td>
                    <td><a href="/pokemons/${exchange.pokemonExp.id}">${exchange.pokemonExp.nickname} owned by ${exchange.pokemonExp.owner.identifier}</a></td>
                    <td><a href="/pokemons/${exchange.pokemonDest.id}">${exchange.pokemonDest.nickname} owned by ${exchange.pokemonDest.owner.identifier}</a></td>
                    <td>${exchange.status}</td>
                </tr>
                </#list>
            </tbody>
        </table>

        <#if exchanges?size == 0>
            <p>${exp.identifier} has not proposed any exchange yet. But that won't last long!</p>
        </#if>
    </#if>
</div>

</body>
</html>