
package apisjava;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import javax.swing.SwingWorker;
import javax.swing.DefaultListModel;
import javax.swing.DefaultComboBoxModel;



/**
 *
 * @author dell
 */
public class PokeAPi extends javax.swing.JFrame {

private javax.swing.DefaultListModel<String> listModel = new javax.swing.DefaultListModel<>();
private DefaultComboBoxModel<String> tiposModel = new DefaultComboBoxModel<>();


    /**
     * Creates new form PokeAPi
     */
    public PokeAPi() {
    initComponents();
    jComboBox1.setModel(tiposModel);

    cargarTiposEnCombo();

    jListResultados.setModel(listModel);

    jTextFieldNombreResultado.setEditable(false);
    jTextArea2.setEditable(false);
    lblSprite.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
}
private void cargarTiposEnCombo() {
    tiposModel.removeAllElements();
    tiposModel.addElement("Cargando...");

    new SwingWorker<String[], Void>() {
        @Override
        protected String[] doInBackground() throws Exception {
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

                HttpGet request = new HttpGet("https://pokeapi.co/api/v2/type");
                try (CloseableHttpResponse response = httpClient.execute(request)) {

                    int status = response.getStatusLine().getStatusCode();
                    if (status != 200) throw new Exception("HTTP " + status);

                    String body = EntityUtils.toString(response.getEntity());

                    Gson gson = new Gson();
                    JsonObject obj = gson.fromJson(body, JsonObject.class);

                    var results = obj.getAsJsonArray("results");

                    String[] tipos = new String[results.size() + 1];
                    tipos[0] = "Todos"; // opcional

                    for (int i = 0; i < results.size(); i++) {
                        String name = results.get(i).getAsJsonObject().get("name").getAsString();
                        tipos[i + 1] = name;
                    }

                    return tipos;
                }
            }
        }

        @Override
        protected void done() {
            try {
                String[] tipos = get();
                tiposModel.removeAllElements();
                for (String t : tipos) {
                    tiposModel.addElement(t);
                }
            } catch (Exception e) {
                tiposModel.removeAllElements();
                tiposModel.addElement("Error cargando tipos");
            }
        }
    }.execute();
}




    private void buscarPokemonDesdeUI() {
        String nombreApi = jTextFieldNombre.getText().trim().toLowerCase();

        if (nombreApi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un nombre de Pokémon.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
       jButtonBuscar.setEnabled(false);
        lblSprite.setIcon(null);
        lblSprite.setText("Cargando...");
        jTextFieldNombreResultado.setText("");
        jTextArea2.setText("");
        listModel.clear();

        new SwingWorker<PokemonData, Void>() {
            @Override
            protected PokemonData doInBackground() throws Exception {
                return fetchPokemon(nombreApi);
            }

            @Override
            protected void done() {
                jButtonBuscar.setEnabled(true);
                try {
                    PokemonData p = get();

                    listModel.addElement(p.name);

                    renderPokemon(p);

                } catch (Exception ex) {
                    lblSprite.setIcon(null);
                    lblSprite.setText(" ");
                    JOptionPane.showMessageDialog(PokeAPi.this,
                            "No se encontró ese Pokémon: " + nombreApi,
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    private PokemonData fetchPokemon(String nombreApi) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpGet request = new HttpGet("https://pokeapi.co/api/v2/pokemon/" + nombreApi);

            try (CloseableHttpResponse response = httpClient.execute(request)) {

                int status = response.getStatusLine().getStatusCode();
                if (status != 200) throw new Exception("HTTP " + status);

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

                return new PokemonData(pokemonName, pokemonType, pokemonWeight, pokemonHeight, imageUrl);
            }
        }
    }
    private void renderPokemon(PokemonData p) throws Exception {
        // Nombre
        jTextFieldNombreResultado.setText(p.name);

        // Detalles
        jTextArea2.setText(
                "Tipo: " + p.type + "\n" +
                "Peso: " + p.weight + "\n" +
                "Tamaño: " + p.height
        );

        // Sprite
        if (p.spriteUrl != null && !p.spriteUrl.equals("null")) {
            BufferedImage img = ImageIO.read(new URL(p.spriteUrl));

            int w = Math.max(lblSprite.getWidth(), 96);
            int h = Math.max(lblSprite.getHeight(), 96);

            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            lblSprite.setIcon(new ImageIcon(scaled));
            lblSprite.setText("");
        } else {
            lblSprite.setIcon(null);
            lblSprite.setText("Sin sprite");
        }
    }
    private static class PokemonData {
        String name;
        String type;
        int weight;
        int height;
        String spriteUrl;

        PokemonData(String name, String type, int weight, int height, String spriteUrl) {
            this.name = name;
            this.type = type;
            this.weight = weight;
            this.height = height;
            this.spriteUrl = spriteUrl;
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        jButtonBuscar = new javax.swing.JButton();
        jTextFieldNombre = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jLabelNombre = new javax.swing.JLabel();
        jLabelDetalles = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextArea2 = new javax.swing.JTextArea();
        jLabelImagen = new javax.swing.JLabel();
        lblSprite = new javax.swing.JLabel();
        jTextFieldNombreResultado = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jListResultados = new javax.swing.JList<>();

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane2.setViewportView(jTextArea1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Busqueda"));

        jButtonBuscar.setText("Buscar pokémon");
        jButtonBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonBuscarActionPerformed(evt);
            }
        });

        jLabel1.setText("Buscar nombre:");

        jLabel2.setText("Tipo:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1)
                    .addComponent(jButtonBuscar, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE)
                    .addComponent(jTextFieldNombre)
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButtonBuscar)
                .addGap(14, 14, 14))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Resultados selección"));

        jLabelNombre.setText("Nombre pokémon");

        jLabelDetalles.setText("Detalles");

        jTextArea2.setEditable(false);
        jTextArea2.setColumns(20);
        jTextArea2.setRows(5);
        jScrollPane3.setViewportView(jTextArea2);

        jLabelImagen.setText("Sprite del pokémon");

        jTextFieldNombreResultado.setEditable(false);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(82, 82, 82)
                                .addComponent(jLabelDetalles))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(22, 22, 22)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabelNombre)
                                    .addComponent(jLabelImagen)
                                    .addComponent(lblSprite, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jTextFieldNombreResultado, javax.swing.GroupLayout.DEFAULT_SIZE, 186, Short.MAX_VALUE))))
                        .addGap(0, 12, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabelNombre)
                .addGap(7, 7, 7)
                .addComponent(jTextFieldNombreResultado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabelImagen)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSprite, javax.swing.GroupLayout.DEFAULT_SIZE, 132, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabelDetalles)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jLabel3.setText("Resultados de la busqueda");

        jScrollPane4.setViewportView(jListResultados);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addComponent(jLabel3))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4)
                        .addGap(6, 6, 6))
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonBuscarActionPerformed
                        
     buscarPokemonDesdeUI();
    }//GEN-LAST:event_jButtonBuscarActionPerformed
private void mostrarPokemon(String nombreApi) throws Exception {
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


    jTextFieldNombreResultado.setText(pokemonName);


    jTextArea2.setText(
            "Tipo: " + pokemonType + "\n" +
            "Peso: " + pokemonWeight + "\n" +
            "Tamaño: " + pokemonHeight
    );

    // 3) Sprite (descargar + escalar)
    BufferedImage image = ImageIO.read(new URL(imageUrl));

    int w = Math.max(lblSprite.getWidth(), 96);
    int h = Math.max(lblSprite.getHeight(), 96);

    Image scaled = image.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    lblSprite.setIcon(new ImageIcon(scaled));
    lblSprite.setText("");

    response.close();
    httpClient.close();
}

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PokeAPi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PokeAPi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PokeAPi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PokeAPi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PokeAPi().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButtonBuscar;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabelDetalles;
    private javax.swing.JLabel jLabelImagen;
    private javax.swing.JLabel jLabelNombre;
    private javax.swing.JList<String> jListResultados;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextArea jTextArea2;
    private javax.swing.JTextField jTextFieldNombre;
    private javax.swing.JTextField jTextFieldNombreResultado;
    private javax.swing.JLabel lblSprite;
    // End of variables declaration//GEN-END:variables
}
