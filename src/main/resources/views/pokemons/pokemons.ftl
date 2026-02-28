<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <#if error??>
        <div class="error">An error occurred: ${error}</div>
    <#else>
        <h1>Pokemon List</h1>

        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Nickname</th>
                    <th>Level</th>
                    <th>Owner</th>
                </tr>
            </thead>
            <tbody>
                <#list pokemons as pokemon>
                <tr class="data-row">
                    <td><a href="/pokemons/${pokemon.id}">${pokemon.id}</a></td>
                    <td>${pokemon.species.name}</td>
                    <td><a href="/pokemons/${pokemon.id}">${pokemon.nickname}</a></td>
                    <td>${pokemon.level}</td>
                    <td><a href="/users/${pokemon.owner.id}">${pokemon.owner.identifier}</a></td>
                </tr>
                </#list>
            </tbody>
        </table>

        <#if pokemons?size == 0>
            <p>Nobody has a Pokemon yet. But that won't last long!</p>
        </#if>
    </#if>
</div>

</body>
</html>
