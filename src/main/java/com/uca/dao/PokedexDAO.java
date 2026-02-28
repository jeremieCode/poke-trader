package com.uca.dao;

import com.uca.entity.PokedexEntity;
import com.uca.exceptions.ServiceException;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class PokedexDAO {

    private static final Map<Integer, PokedexEntity> cache = new HashMap<>();

    public PokedexEntity getById(int id) throws ServiceException {
        if (id <= 0 || id > 1008) {
            throw new IllegalArgumentException("This number does not exist in the Pokedex (1-1008).");
        }

        if (cache.containsKey(id)) {
            return cache.get(id);
        }

        try {
            URL pokemonUrl = new URL(String.format("https://pokeapi.co/api/v2/pokemon/%d", id));
            URL speciesUrl = new URL(String.format("https://pokeapi.co/api/v2/pokemon-species/%d", id));

            HttpURLConnection pokemonConnection = getConnectionByURL(pokemonUrl);
            HttpURLConnection speciesConnection = getConnectionByURL(speciesUrl);

            PokedexEntity entity = parseFromJSON(
                    resultToJSON(pokemonConnection),
                    resultToJSON(speciesConnection));

            cache.put(id, entity);

            return entity;

        } catch (MalformedURLException e) {
            throw new ServiceException("Malformed PokeAPI URL for id " + id);
        }
    }

    private HttpURLConnection getConnectionByURL(URL url) throws ServiceException {
        try {
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            if (connection.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND) {
                throw new ServiceException("PokeAPI resource not found: " + url);
            }

            return connection;
        } catch (IOException e) {
            throw new ServiceException("Error connecting to API: " + e.getMessage());
        }
    }

    private JSONObject resultToJSON(HttpURLConnection connection) throws ServiceException {
        try {
            StringBuilder jsonString = new StringBuilder();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }
            reader.close();

            return new JSONObject(jsonString.toString());
        } catch (IOException e) {
            throw new ServiceException("Error reading API response: " + e.getMessage());
        }
    }

    private PokedexEntity parseFromJSON(JSONObject pokemon, JSONObject species) throws ServiceException {
        PokedexEntity pokedex = new PokedexEntity();

        pokedex.setId(pokemon.getInt("id"));

        JSONArray names = species.getJSONArray("names");
        String englishName = null;
        for (int i = 0; i < names.length(); i++) {
            JSONObject nameObj = names.getJSONObject(i);
            if ("en".equals(nameObj.getJSONObject("language").getString("name"))) {
                englishName = nameObj.getString("name");
                break;
            }
        }
        if (englishName == null) {
            englishName = pokemon.getString("name");
            System.err.println("[WARN] English name not found for Pokemon #" + pokemon.getInt("id") +
                    ": using default name: " + englishName);
        }
        pokedex.setName(englishName);

        pokedex.setSpriteURL(pokemon.getJSONObject("sprites").getString("front_default"));

        return pokedex;
    }
}
