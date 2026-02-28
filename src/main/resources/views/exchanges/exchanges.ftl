<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <#if error??>
        <div class="error">An error occurred: ${error}</div>
    <#else>
        <h1>Exchange List</h1>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Sender Pokemon</th>
                    <th>Sender</th>
                    <th>Recipient Pokemon</th>
                    <th>Recipient</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <#list exchanges as exchange>
                <tr class="data-row">
                    <td><a href="/exchanges/${exchange.id}">${exchange.id}</a></td>
                    <td><a href="/pokemons/${exchange.pokemonExp.id}">${exchange.pokemonExp.nickname} owned by ${exchange.pokemonExp.owner.identifier}</a></td>
                    <td><a href="/users/${exchange.pokemonExp.owner.id}">${exchange.pokemonExp.owner.identifier}</a></td>
                    <td><a href="/pokemons/${exchange.pokemonDest.id}">${exchange.pokemonDest.nickname} owned by ${exchange.pokemonDest.owner.identifier}</a></td>
                    <td><a href="/users/${exchange.pokemonDest.owner.id}">${exchange.pokemonDest.owner.identifier}</a></td>
                    <td>${exchange.status}</td>
                </tr>
                </#list>
            </tbody>
        </table>

        <#if exchanges?size == 0>
            <p>No Pokemon exchange has taken place yet. But that won't last long!</p>
        </#if>

        <#if connectedUser??>
            <h1>Propose a new exchange</h1>
            <form method="POST" action="/exchanges/start">
                <input type="number" name="exp" placeholder="ID of one of your Pokemon">
                <input type="number" name="dest" placeholder="ID of another trainer's Pokemon">
                <button type="submit">Start Exchange</button>
            </form>
        </#if>
    </#if>
</div>

</body>
</html>
