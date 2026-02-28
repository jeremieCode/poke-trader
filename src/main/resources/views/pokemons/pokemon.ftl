<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <#if error??>
        <div class="error">An error occurred: ${error}</div>
    <#else>
        <h1>Pokemon #${pokemon.id} (${pokemon.nickname}) owned by ${pokemon.owner.firstName} ${pokemon.owner.lastName}</h1>
        <hr>

        <div class="informations">
            <img class="pokemon" src="${pokemon.species.spriteURL}" alt="Image ofPokemon ${pokemon.species.name}">

            <table>
                <tr>
                    <th>Pokemon ID:</th>
                    <td>${pokemon.id}</td>
                </tr>
                <tr>
                    <th>Pokédex Number:</th>
                    <td>${pokemon.species.id}</td>
                </tr>
                <tr>
                    <th>Pokemon Name:</th>
                    <td>${pokemon.species.name}</td>
                </tr>
                <tr>
                    <th>Nickname:</th>
                    <td>${pokemon.nickname}</td>
                </tr>
                <tr>
                    <th>Level:</th>
                    <td>${pokemon.level}</td>
                </tr>
                <tr>
                    <th>Pokemon Owner:</th>
                    <td><a href="/users/${pokemon.owner.id}">${pokemon.owner.identifier}</a></td>
                </tr>
            </table>
        </div>

        <#if connectedUser?? && pokemon.owner.id == connectedUser.id>
        <hr>
        <div class="actions">
            <form method="POST" action="/pokemons/${pokemon.id}/levelup">
                <button type="submit">⬆ Level Up</button>
            </form>

            <form method="POST" action="/pokemons/${pokemon.id}/rename">
                <input type="text" name="nickname" placeholder="New nickname">
                <button type="submit">Rename</button>
            </form>

            <form method="POST" action="/pokemons/${pokemon.id}/delete">
                <button type="submit" class="btn-danger">Delete ${pokemon.nickname}</button>
            </form>
        </div>
        </#if>
    </#if>
</div>

</body>
</html>
