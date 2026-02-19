package apisjava;

import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

public class APIsJava {

    public static void main(String[] args) {

        while (true) {
            String nombreApi = JOptionPane.showInputDialog(null, "Ingrese el nombre del Pokémon: ", "Input", JOptionPane.QUESTION_MESSAGE);

            if (nombreApi == null) {
                // Cancel
                break;
            }

            nombreApi = nombreApi.trim().toLowerCase();
            if (nombreApi.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No puede dejar este campo vacío.", "Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            try {
                mostrarPokemon(nombreApi);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "No se encontró ese Pokémon: " + nombreApi, "Error", JOptionPane.ERROR_MESSAGE);
            }

            int op = JOptionPane.showConfirmDialog(null, "¿Deseas buscar otro Pokémon?", "Buscar otro Pokémon", JOptionPane.YES_NO_OPTION);
            if (op != JOptionPane.YES_OPTION) break;
        }
    }

    static void mostrarPokemon(String nombreApi) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();

        HttpGet request = new HttpGet("https://pokeapi.co/api/v2/pokemon/" + nombreApi);
        CloseableHttpResponse response = httpClient.execute(request);

        int status = response.getStatusLine().getStatusCode();
        if (status != 200) {
            response.close();
            httpClient.close();
            throw new Exception("HTTP " + status);
        }

        String responseBody = EntityUtils.toString(response.getEntity());

        Gson gson = new Gson();
        JsonObject pokemonObject = gson.fromJson(responseBody, JsonObject.class);

        String pokemonName = pokemonObject.get("name").getAsString();
        String pokemonType = pokemonObject
                .getAsJsonArray("types")
                .get(0).getAsJsonObject()
                .getAsJsonObject("type")
                .get("name").getAsString();

        int pokemonWeight = pokemonObject.get("weight").getAsInt();
        int pokemonHeight = pokemonObject.get("height").getAsInt();

        String imageUrl = pokemonObject
                .getAsJsonObject("sprites")
                .get("front_default").getAsString();

        BufferedImage image = ImageIO.read(new URL(imageUrl));
        ImageIcon icon = new ImageIcon(image);

        JLabel label = new JLabel(
                "<html><b>Pokemon:</b> " + pokemonName +
                "<br><b>Tipo:</b> " + pokemonType +
                "<br><b>Peso:</b> " + pokemonWeight +
                "<br><b>Tamaño:</b> " + pokemonHeight +
                "</html>",
                icon,
                JLabel.CENTER
        );

        JOptionPane.showMessageDialog(null, label, "Información del Pokémon", JOptionPane.INFORMATION_MESSAGE);

        response.close();
        httpClient.close();
    }
}