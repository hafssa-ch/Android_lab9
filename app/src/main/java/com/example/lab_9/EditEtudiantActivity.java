package com.example.lab_9;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.lab_9.beans.Etudiant;
import java.util.HashMap;
import java.util.Map;

public class EditEtudiantActivity extends AppCompatActivity {

    private EditText nom, prenom;
    private Spinner ville;
    private RadioButton m, f;
    private Button updateButton;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;
    private int etudiantId;

    private static final String updateUrl = "http://10.0.2.2/Android9/ws/updateEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_etudiant);

        // Récupérer l'ID de l'étudiant passé par l'intent
        etudiantId = getIntent().getIntExtra("id", -1);

        // Initialiser les vues
        nom = findViewById(R.id.nom);
        prenom = findViewById(R.id.prenom);
        ville = findViewById(R.id.ville);
        m = findViewById(R.id.m);
        f = findViewById(R.id.f);
        updateButton = findViewById(R.id.update);
        progressBar = findViewById(R.id.progressBar);

        requestQueue = Volley.newRequestQueue(this);

        // Charger les données de l'étudiant
        if (etudiantId != -1) {
            loadEtudiantData();
        }

        updateButton.setOnClickListener(v -> updateEtudiant());
    }

    private void loadEtudiantData() {
        // Récupérer les données de l'étudiant depuis l'intent
        String nomValue = getIntent().getStringExtra("nom");
        String prenomValue = getIntent().getStringExtra("prenom");
        String villeValue = getIntent().getStringExtra("ville");
        String sexeValue = getIntent().getStringExtra("sexe");

        nom.setText(nomValue);
        prenom.setText(prenomValue);

        // Sélectionner la ville dans le spinner
        String[] villes = getResources().getStringArray(R.array.villes);
        for (int i = 0; i < villes.length; i++) {
            if (villes[i].equals(villeValue)) {
                ville.setSelection(i);
                break;
            }
        }

        // Sélectionner le sexe
        if (sexeValue.equals("homme")) {
            m.setChecked(true);
        } else {
            f.setChecked(true);
        }
    }

    private void updateEtudiant() {
        String nomValue = nom.getText().toString().trim();
        String prenomValue = prenom.getText().toString().trim();
        String villeValue = ville.getSelectedItem().toString();
        String sexeValue = m.isChecked() ? "homme" : "femme";

        if (nomValue.isEmpty() || prenomValue.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        updateButton.setEnabled(false);

        StringRequest request = new StringRequest(Request.Method.POST, updateUrl,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    updateButton.setEnabled(true);
                    Toast.makeText(EditEtudiantActivity.this, "Étudiant modifié avec succès!", Toast.LENGTH_SHORT).show();
                    finish(); // Retourner à l'activité précédente
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    updateButton.setEnabled(true);
                    Toast.makeText(EditEtudiantActivity.this, "Erreur: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(etudiantId));
                params.put("nom", nomValue);
                params.put("prenom", prenomValue);
                params.put("ville", villeValue);
                params.put("sexe", sexeValue);
                return params;
            }
        };

        requestQueue.add(request);
    }
}