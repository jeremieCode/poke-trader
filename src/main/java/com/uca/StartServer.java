package com.uca;

import com.uca.core.ExchangeCore;
import com.uca.core.PokemonCore;
import com.uca.core.UserCore;
import com.uca.dao.DbInitializer;
import com.uca.entity.ExchangeEntity;
import com.uca.entity.PokedexEntity;
import com.uca.entity.PokemonEntity;
import com.uca.entity.UserEntity;
import com.uca.exceptions.ServiceException;
import com.uca.gui.LandingGUI;
import com.uca.gui.LoginGUI;
import com.uca.gui.PokemonGUI;
import com.uca.gui.UserGUI;
import com.uca.gui.ExchangeGUI;
import com.uca.security.AuthService;
import spark.Request;

import java.time.LocalDate;
import java.util.Random;

import static spark.Spark.*;

public class StartServer {
    public static final int NB_POKEMONS = 1008;

    public static void main(String[] args) {
        staticFiles.location("/static/");
        port(8081);

        DbInitializer.init(false);

        exception(Exception.class, (e, req, res) -> {
            res.status(500);
            res.body("An internal error occurred. Please try again.");
        });
        notFound((req, res) -> {
            res.type("text/plain");
            return "404 - Page not found.";
        });
        internalServerError((req, res) -> {
            res.type("text/plain");
            return "500 - Internal server error.";
        });

        get("/", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            return LandingGUI.getLandingPage(connectedUser);
        });

        get("/login", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser != null) {
                res.redirect("/");
                return null;
            }
            return LoginGUI.getLoginPage(req.queryParams("error"));
        });

        post("/login", (req, res) -> {
            if (req.queryParams("identifier") != null) {
                String username = req.queryParams("identifier");
                String password = req.queryParams("password");

                UserEntity userEntity = new UserEntity();
                userEntity.setIdentifier(username);
                userEntity.setPassword(password);

                String token;
                try {
                    token = AuthService.login(userEntity);
                } catch (Exception e) {
                    res.redirect("/login?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
                    return "";
                }

                res.cookie("/", "auth", token, 36000, false, true);

                try {
                    authenticateUser(userEntity);
                } catch (Exception e) {
                    // Non-critical: dailyPokemon assignment failed, continue anyway
                }
            }
            res.redirect("/");
            return "";
        });

        get("/logout", (req, res) -> {
            res.removeCookie("auth");
            res.redirect("/");
            return "";
        });

        get("/signin", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser != null) {
                res.redirect("/");
                return null;
            }
            return LoginGUI.getSigninPage();
        });

        post("/signin", (req, res) -> {
            if (req.queryParams("identifier") != null) {
                String firstname = req.queryParams("firstname");
                String lastname = req.queryParams("lastname");
                String username = req.queryParams("identifier");
                String password = req.queryParams("password");

                try {
                    UserCore.create(firstname, lastname, username, password);
                } catch (ServiceException e) {
                    res.redirect("/signin");
                    return "";
                }

                UserEntity userEntity = new UserEntity();
                userEntity.setIdentifier(username);
                userEntity.setPassword(password);

                String token;
                try {
                    token = AuthService.login(userEntity);
                } catch (Exception e) {
                    res.redirect("/login");
                    return "";
                }

                res.cookie("/", "auth", token, 36000, false, true);

                try {
                    authenticateUser(userEntity);
                } catch (Exception e) {
                    // Non-critical: dailyPokemon assignment failed, continue anyway
                }
            }
            res.redirect("/");
            return "";
        });

        get("/signout", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            res.removeCookie("auth");
            UserCore.delete(connectedUser.getId());
            res.redirect("/");
            return "";
        });

        get("/users", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            return UserGUI.getAllUsers(connectedUser);
        });

        get("/users/:id-user", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            int userId = parseIdFromRequest(req, "id-user");
            if (userId == -1) {
                res.status(400);
                return null;
            }
            return UserGUI.getUser(connectedUser, userId);
        });

        get("/pokemons", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            return PokemonGUI.getAllPokemons(connectedUser);
        });

        get("/users/:id-user/:id-pkmn", (req, res) -> {
            int pokemonId = parseIdFromRequest(req, "id-pkmn");
            if (pokemonId == -1) {
                res.status(400);
                return null;
            }
            res.redirect("/pokemons/" + pokemonId);
            return null;
        });

        get("/pokemons/:id-pkmn", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            int pokemonId = parseIdFromRequest(req, "id-pkmn");
            if (pokemonId == -1) {
                res.status(400);
                return null;
            }
            return PokemonGUI.getPokemon(connectedUser, pokemonId);
        });

        post("/pokemons/:id-pkmn/levelup", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int pokemonId = parseIdFromRequest(req, "id-pkmn");
            if (pokemonId == -1) {
                res.status(400);
                return null;
            }
            PokemonEntity pokemon = PokemonCore.getById(pokemonId);
            if (connectedUser.getNbUpgrades() > 0
                    && pokemon.getLevel() < 100
                    && connectedUser.getId() == pokemon.getOwner().getId()) {
                UserCore.useOneUpgrade(connectedUser);
                PokemonCore.update(pokemonId, pokemon.getSpecies(), pokemon.getNickname(),
                        pokemon.getLevel() + 1, pokemon.getOwner());
            }
            res.redirect("/pokemons/" + pokemonId);
            return null;
        });

        post("/pokemons/:id-pkmn/rename", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int pokemonId = parseIdFromRequest(req, "id-pkmn");
            if (pokemonId == -1) {
                res.status(400);
                return null;
            }
            String nickname = req.queryParams("nickname");
            if (nickname == null || nickname.trim().isEmpty()) {
                res.redirect("/pokemons/" + pokemonId);
                return null;
            }
            PokemonEntity pokemon = PokemonCore.getById(pokemonId);
            if (connectedUser.getId() == pokemon.getOwner().getId()) {
                PokemonCore.update(pokemonId, pokemon.getSpecies(), nickname.trim(),
                        pokemon.getLevel(), pokemon.getOwner());
            }
            res.redirect("/pokemons/" + pokemonId);
            return null;
        });

        post("/pokemons/:id-pkmn/delete", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int pokemonId = parseIdFromRequest(req, "id-pkmn");
            if (pokemonId == -1) {
                res.status(400);
                return null;
            }
            PokemonEntity pokemon = PokemonCore.getById(pokemonId);
            if (connectedUser.getId() == pokemon.getOwner().getId()) {
                PokemonCore.delete(pokemonId);
            }
            res.redirect("/users/" + connectedUser.getId());
            return null;
        });

        get("/exchanges", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            return ExchangeGUI.getAllExchanges(connectedUser);
        });

        get("/exchanges/exp/:id-user", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            int userId = parseIdFromRequest(req, "id-user");
            if (userId == -1) {
                res.status(400);
                return null;
            }
            return ExchangeGUI.getAllByExp(connectedUser, userId);
        });

        get("/exchanges/dest/:id-user", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            int userId = parseIdFromRequest(req, "id-user");
            if (userId == -1) {
                res.status(400);
                return null;
            }
            return ExchangeGUI.getAllByDest(connectedUser, userId);
        });

        get("/exchanges/:id-exchange", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            int exchangeId = parseIdFromRequest(req, "id-exchange");
            if (exchangeId == -1) {
                res.status(400);
                return null;
            }
            return ExchangeGUI.getExchange(connectedUser, exchangeId);
        });

        post("/exchanges/start", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int idPokemonExp = parseQueryParamAsInt(req, "exp");
            if (idPokemonExp == -1) {
                res.status(400);
                return null;
            }
            int idPokemonDest = parseQueryParamAsInt(req, "dest");
            if (idPokemonDest == -1) {
                res.status(400);
                return null;
            }
            PokemonEntity exp = PokemonCore.getById(idPokemonExp);
            PokemonEntity dest = PokemonCore.getById(idPokemonDest);
            if (connectedUser.getId() == exp.getOwner().getId()) {
                ExchangeEntity exch = ExchangeCore.create(exp, dest, "PROPOSED");
                res.redirect("/exchanges/" + exch.getId());
            } else {
                res.redirect("/exchanges");
            }
            return null;
        });

        post("/exchanges/:id-exchange/cancel", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int exchangeId = parseIdFromRequest(req, "id-exchange");
            if (exchangeId == -1) {
                res.status(400);
                return null;
            }
            ExchangeEntity exchange = ExchangeCore.getById(exchangeId);
            if (connectedUser.getId() == exchange.getPokemonExp().getOwner().getId()) {
                ExchangeCore.update(exchangeId, exchange.getPokemonExp(), exchange.getPokemonDest(), "CANCELLED");
            }
            res.redirect("/exchanges");
            return null;
        });

        post("/exchanges/:id-exchange/agree", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int exchangeId = parseIdFromRequest(req, "id-exchange");
            if (exchangeId == -1) {
                res.status(400);
                return null;
            }
            ExchangeEntity exchange = ExchangeCore.getById(exchangeId);
            if (connectedUser.getId() == exchange.getPokemonDest().getOwner().getId()) {
                PokemonEntity exp = exchange.getPokemonExp();
                PokemonEntity dest = exchange.getPokemonDest();
                UserEntity userExp = exp.getOwner();
                UserEntity userDest = dest.getOwner();
                PokemonCore.update(exp.getId(), exp.getSpecies(), exp.getNickname(), exp.getLevel(), userDest);
                PokemonCore.update(dest.getId(), dest.getSpecies(), dest.getNickname(), dest.getLevel(), userExp);
                ExchangeCore.update(exchangeId, exchange.getPokemonExp(), exchange.getPokemonDest(), "AGREED");
            }
            res.redirect("/exchanges");
            return null;
        });

        post("/exchanges/:id-exchange/disagree", (req, res) -> {
            UserEntity connectedUser = getAuthenticatedUser(req);
            if (connectedUser == null) {
                res.redirect("/login");
                return null;
            }
            int exchangeId = parseIdFromRequest(req, "id-exchange");
            if (exchangeId == -1) {
                res.status(400);
                return null;
            }
            ExchangeEntity exchange = ExchangeCore.getById(exchangeId);
            if (connectedUser.getId() == exchange.getPokemonDest().getOwner().getId()) {
                ExchangeCore.update(exchangeId, exchange.getPokemonExp(), exchange.getPokemonDest(), "DISAGREED");
            }
            res.redirect("/exchanges");
            return null;
        });
    }

    private static int parseIdFromRequest(Request req, String idName) {
        String id = req.params(":" + idName);
        if (id == null)
            return -1;
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int parseQueryParamAsInt(Request req, String paramName) {
        String value = req.queryParams(paramName);
        if (value == null)
            return -1;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static UserEntity getAuthenticatedUser(Request req) throws ServiceException {
        String token = req.cookie("auth");
        if (token == null)
            return null;

        UserEntity infoUser = AuthService.introspect(token);
        if (infoUser == null)
            return null;

        return UserCore.getById(infoUser.getId());
    }

    private static void authenticateUser(UserEntity user) throws ServiceException {
        UserEntity connectedUser = UserCore.getByIdentifier(user.getIdentifier(), false);

        if (!connectedUser.getLastConnection().isEqual(LocalDate.now())) {
            int randomId = new Random().nextInt(NB_POKEMONS) + 1;
            PokedexEntity species = PokemonCore.getPokedexById(randomId);
            PokemonCore.create(species, species.getName(), 1, connectedUser);
            UserCore.resetNbUpgrades(connectedUser);
        }

        UserCore.updateLastConnection(connectedUser);
    }
}
