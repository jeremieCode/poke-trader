<#ftl encoding="utf-8">
<#include "/global/header.ftl">

<div class="content">
    <#if error??>
        <div class="error">An error occurred: ${error}</div>
    <#else>
        <h1>Exchange #${exchange.id} between Pokemon ${exchange.pokemonExp.nickname} and ${exchange.pokemonDest.nickname}</h1>

        <div class="informations">
            <img class="pokemon" src="${exchange.pokemonExp.species.spriteURL}" alt="Image ofPokemon ${exchange.pokemonExp.species.name}">

            <table>
                <tr>
                    <th>Exchange ID:</th>
                    <td>${exchange.id}</td>
                </tr>
                <tr>
                    <th>SenderPokemon:</th>
                    <td><a href="/pokemons/${exchange.pokemonExp.id}">${exchange.pokemonExp.nickname}</a></td>
                </tr>
                <tr>
                    <th>SenderPokemon Owner:</th>
                    <td><a href="/users/${exchange.pokemonExp.owner.id}">${exchange.pokemonExp.owner.identifier}</a></td>
                </tr>
                <tr>
                    <th>RecipientPokemon:</th>
                    <td><a href="/pokemons/${exchange.pokemonDest.id}">${exchange.pokemonDest.nickname}</a></td>
                </tr>
                <tr>
                    <th>RecipientPokemon Owner:</th>
                    <td><a href="/users/${exchange.pokemonDest.owner.id}">${exchange.pokemonDest.owner.identifier}</a></td>
                </tr>
                <tr>
                    <th>Exchange Status:</th>
                    <td>${exchange.status}</td>
                </tr>
            </table>

            <img class="pokemon" src="${exchange.pokemonDest.species.spriteURL}" alt="Image ofPokemon ${exchange.pokemonDest.species.name}">
        </div>

        <#if connectedUser?? && connectedUser.id == exchange.pokemonExp.owner.id && exchange.status == "PROPOSED">
            <div class="actions">
                <form method="POST" action="/exchanges/${exchange.id}/cancel">
                    <button type="submit">Cancel Exchange</button>
                </form>
            </div>
        </#if>

        <#if connectedUser?? && connectedUser.id == exchange.pokemonDest.owner.id && exchange.status == "PROPOSED">
            <div class="actions">
                <form method="POST" action="/exchanges/${exchange.id}/agree">
                    <button type="submit">Accept Exchange</button>
                </form>
                <form method="POST" action="/exchanges/${exchange.id}/disagree">
                    <button type="submit" class="btn-outline">Decline Exchange</button>
                </form>
            </div>
        </#if>
    </#if>
</div>

</body>
</html>
