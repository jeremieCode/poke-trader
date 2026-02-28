<#ftl encoding="utf-8">
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>PokeTrader</title>
    <link href="/style.css" rel="stylesheet">
</head>
<body>
<header>
    <nav class="topbar">
        <ul style="padding-right: 70px;">
            <li><a href="/">Home</a></li>
            <li>|</li>
            <li><a href="/users">Trainer List</a></li>
            <li>|</li>
            <li><a href="/pokemons">Pokemon List</a></li>
            <li>|</li>
            <li><a href="/exchanges">Exchange List</a></li>
        </ul>

        <#if !connectedUser??>
            <ul>
                <li><a href="/login">Log in</a></li>
                <li><a href="/signin">Sign up</a></li>
            </ul>
        <#else>
            <ul>
                <li>Hello, ${connectedUser.identifier}</li>
                <li>|</li>
                <li><a href="/logout">Log out</a></li>
                <li>|</li>
                <li><a href="/signout">Delete account</a></li>
            </ul>
        </#if>
    </nav>
</header>
