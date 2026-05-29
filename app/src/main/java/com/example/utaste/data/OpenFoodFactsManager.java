package com.example.utaste.data;

import android.util.Log;

import com.example.utaste.model.Ingredient;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

// cette classe gere l appel a l api open food facts reel
public class OpenFoodFactsManager {

    // url de base pour api produit open food facts
    private static final String BASE_URL =
            "https://world.openfoodfacts.org/api/v0/product/";

    // petite classe pour stocker les donnees nutrition
    public static class NutritionInfo {
        public String name;
        public double carbohydrates100g;
        public double fat100g;
        public double proteins100g;
        public double fibers100g;
        public double salt100g;
    }

    // appelle l api open food facts pour un code barre donne
    public NutritionInfo fetchNutrition(String barcode) throws Exception {

        // construit url api produit
        String urlString = BASE_URL + barcode + ".json";
        URL url = new URL(urlString);

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);

        int code = connection.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) {
            throw new Exception("Http error code " + code);
        }

        InputStream is = connection.getInputStream();
        String json = readAll(is);

        // parse objet principal
        JSONObject root = new JSONObject(json);

        // status 1 signifie produit trouve
        int status = root.optInt("status", 0);
        if (status != 1) {
            throw new Exception("Product not found on OpenFoodFacts");
        }

        JSONObject product = root.getJSONObject("product");

        // recupere nom du produit
        String productName = product.optString("product_name", "Unknown ingredient");

        // recupere objet nutriments
        JSONObject nutriments = product.optJSONObject("nutriments");
        if (nutriments == null) {
            throw new Exception("No nutriments information");
        }

        NutritionInfo info = new NutritionInfo();
        info.name = productName;
        // les champs 100g sont ceux documentes par open food facts
        info.carbohydrates100g = nutriments.optDouble("carbohydrates_100g", 0.0);
        info.fat100g = nutriments.optDouble("fat_100g", 0.0);
        info.proteins100g = nutriments.optDouble("proteins_100g", 0.0);
        info.fibers100g = nutriments.optDouble("fiber_100g", 0.0);
        info.salt100g = nutriments.optDouble("salt_100g", 0.0);

        return info;
    }

    // applique les valeurs nutrition recu a un ingredient
    public void applyNutritionToIngredient(Ingredient ingredient, NutritionInfo info) {
        ingredient.setName(info.name);
        ingredient.setCarbohydrates100g(info.carbohydrates100g);
        ingredient.setFat100g(info.fat100g);
        ingredient.setProteins100g(info.proteins100g);
        ingredient.setFibers100g(info.fibers100g);
        ingredient.setSalt100g(info.salt100g);
    }

    // lit entièrement le flux de reponse en string
    private String readAll(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        String line;

        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        reader.close();
        return sb.toString();
    }
}
