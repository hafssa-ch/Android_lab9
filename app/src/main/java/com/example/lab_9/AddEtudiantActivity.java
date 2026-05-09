package com.example.lab_9;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.lab_9.beans.Etudiant;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class AddEtudiantActivity extends AppCompatActivity implements View.OnClickListener {

    private EditText nom, prenom;
    private Spinner ville;
    private RadioButton m, f;
    private Button add;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;
    private static final String insertUrl = "http://10.0.2.2/Android9/ws/createEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_etudiant);

        nom = findViewById(R.id.nom);
        prenom = findViewById(R.id.prenom);
        ville = findViewById(R.id.ville);
        m = findViewById(R.id.m);
        f = findViewById(R.id.f);
        add = findViewById(R.id.add);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);
        add.setOnClickListener(this);
        String[] villes = {"Casablanca", "Rabat", "Marrakech"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                villes
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ville.setAdapter(adapter);
        Toast.makeText(this, "Activité Ajout ouverte", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onClick(View v) {
        try {
            if (v == add) {
                Toast.makeText(this, "1. onClick début", Toast.LENGTH_SHORT).show();
                if (validateFields()) {
                    Toast.makeText(this, "2. validation OK", Toast.LENGTH_SHORT).show();
                    envoyerEtudiant();
                } else {
                    Toast.makeText(this, "validation échouée", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "ERREUR: " + e.toString(), Toast.LENGTH_LONG).show();
            Log.e("CRASH", "Erreur dans onClick", e);
        }
    }

    private boolean validateFields() {
        try {
            String nomStr = nom.getText().toString().trim();
            String prenomStr = prenom.getText().toString().trim();

            if (nomStr.isEmpty()) {
                nom.setError("Le nom est requis");
                nom.requestFocus();
                return false;
            }
            if (prenomStr.isEmpty()) {
                prenom.setError("Le prénom est requis");
                prenom.requestFocus();
                return false;
            }
            return true;
        } catch (Exception e) {
            Toast.makeText(this, "ERREUR validate: " + e.toString(), Toast.LENGTH_LONG).show();
            return false;
        }
    }


    private void envoyerEtudiant() {
        progressBar.setVisibility(View.VISIBLE);
        add.setEnabled(false);

        StringRequest request = new StringRequest(Request.Method.POST, insertUrl,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    add.setEnabled(true);
                    Log.d("RAW_RESPONSE", response);

                    try {
                        // Essayer de parser comme un tableau d'étudiants
                        if (response.trim().startsWith("[")) {
                            Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
                            Collection<Etudiant> etudiants = new Gson().fromJson(response, type);
                            Toast.makeText(AddEtudiantActivity.this, "Ajout réussi !", Toast.LENGTH_SHORT).show();
                            clearFields();
                        }
                        // Sinon, essayer de parser comme un objet avec un champ "success"
                        else {
                            JsonObject jsonObject = JsonParser.parseString(response).getAsJsonObject();
                            if (jsonObject.has("success") && jsonObject.get("success").getAsBoolean()) {
                                Toast.makeText(AddEtudiantActivity.this,
                                        jsonObject.has("message") ? jsonObject.get("message").getAsString() : "Ajout effectué",
                                        Toast.LENGTH_SHORT).show();
                                clearFields();
                            } else {
                                Toast.makeText(AddEtudiantActivity.this, "Erreur serveur", Toast.LENGTH_LONG).show();
                            }
                        }
                    } catch (Exception e) {
                        Log.e("JSON_ERROR", "Erreur parsing: " + e.getMessage());
                        Toast.makeText(AddEtudiantActivity.this, "Réponse inattendue du serveur", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    add.setEnabled(true);
                    String msg = error.getMessage();
                    if (error.networkResponse != null) {
                        msg += " | Code HTTP: " + error.networkResponse.statusCode;
                        msg += " | Data: " + new String(error.networkResponse.data);
                    }
                    Log.e("VOLLEY", msg);
                    Toast.makeText(AddEtudiantActivity.this, msg, Toast.LENGTH_LONG).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                String sexe = m.isChecked() ? "homme" : "femme";
                Map<String, String> params = new HashMap<>();
                params.put("nom", nom.getText().toString().trim());
                params.put("prenom", prenom.getText().toString().trim());
                params.put("ville", ville.getSelectedItem().toString());
                params.put("sexe", sexe);
                return params;
            }
        };

        requestQueue.add(request);
    }

    private void clearFields() {
        try {
            nom.setText("");
            prenom.setText("");
            ville.setSelection(0);
            m.setChecked(true);
            nom.requestFocus();
            Toast.makeText(this, "clearFields OK", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "ERREUR clearFields: " + e.toString(), Toast.LENGTH_LONG).show();
        }
    }
}