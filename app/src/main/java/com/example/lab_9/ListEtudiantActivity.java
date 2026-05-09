package com.example.lab_9;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.lab_9.beans.Etudiant;
import com.example.lab_9.adapters.EtudiantAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListEtudiantActivity extends AppCompatActivity implements EtudiantAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private EtudiantAdapter adapter;
    private List<Etudiant> etudiantList;
    private RequestQueue requestQueue;

    private static final String loadUrl = "http://10.0.2.2/Android9/ws/loadEtudiant.php";
    private static final String deleteUrl = "http://10.0.2.2/Android9/ws/deleteEtudiant.php";
    private static final String updateUrl = "http://10.0.2.2/Android9/ws/updateEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_etudiant);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);

        etudiantList = new ArrayList<>();
        adapter = new EtudiantAdapter(etudiantList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        loadEtudiants();
    }

    private void loadEtudiants() {
        progressBar.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.GET, loadUrl,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d("RESPONSE", response);

                    try {
                        Type type = new TypeToken<List<Etudiant>>(){}.getType();
                        List<Etudiant> etudiants = new Gson().fromJson(response, type);

                        if (etudiants != null) {
                            etudiantList.clear();
                            etudiantList.addAll(etudiants);
                            adapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        Log.e("JSON_ERROR", "Erreur parsing JSON: " + e.getMessage());
                        Toast.makeText(this, "Erreur de chargement des données", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("VOLLEY", "Erreur: " + error.getMessage());
                    Toast.makeText(this, "Erreur de connexion: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });

        requestQueue.add(request);
    }

    @Override
    public void onEditClick(Etudiant etudiant) {
        Intent intent = new Intent(ListEtudiantActivity.this, EditEtudiantActivity.class);
        intent.putExtra("id", etudiant.getId());
        intent.putExtra("nom", etudiant.getNom());
        intent.putExtra("prenom", etudiant.getPrenom());
        intent.putExtra("ville", etudiant.getVille());
        intent.putExtra("sexe", etudiant.getSexe());
        startActivity(intent);
    }
    @Override
    public void onDeleteClick(Etudiant etudiant) {
        showDeleteConfirmation(etudiant);
    }

    private void showDeleteConfirmation(Etudiant etudiant) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation de suppression")
                .setMessage("Voulez-vous vraiment supprimer " + etudiant.getPrenom() + " " + etudiant.getNom() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> deleteEtudiant(etudiant))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteEtudiant(Etudiant etudiant) {
        progressBar.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.POST, deleteUrl,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Étudiant supprimé avec succès!", Toast.LENGTH_SHORT).show();
                    loadEtudiants(); // Rafraîchir la liste
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("VOLLEY", "Erreur: " + error.getMessage());
                    Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(etudiant.getId()));
                return params;
            }
        };

        requestQueue.add(request);
    }

    private void showEditDialog(Etudiant etudiant) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.activity_edit_etudiant, null);
        builder.setView(dialogView);

        EditText nomEdit = dialogView.findViewById(R.id.nom);
        EditText prenomEdit = dialogView.findViewById(R.id.prenom);
        Spinner villeSpinner = dialogView.findViewById(R.id.ville);
        RadioGroup radioGroup = dialogView.findViewById(R.id.radioGroup);
        RadioButton hommeRadio = dialogView.findViewById(R.id.m);
        RadioButton femmeRadio = dialogView.findViewById(R.id.f);
        Button updateButton = dialogView.findViewById(R.id.update);
        ProgressBar progressBarDialog = dialogView.findViewById(R.id.progressBar);

        nomEdit.setText(etudiant.getNom());
        prenomEdit.setText(etudiant.getPrenom());

        // Sélectionner la ville
        String[] villes = getResources().getStringArray(R.array.villes);
        for (int i = 0; i < villes.length; i++) {
            if (villes[i].equals(etudiant.getVille())) {
                villeSpinner.setSelection(i);
                break;
            }
        }

        // Sélectionner le sexe
        if (etudiant.getSexe().equals("homme")) {
            hommeRadio.setChecked(true);
        } else {
            femmeRadio.setChecked(true);
        }

        AlertDialog dialog = builder.create();

        updateButton.setOnClickListener(v -> {
            String nouveauNom = nomEdit.getText().toString().trim();
            String nouveauPrenom = prenomEdit.getText().toString().trim();
            String nouvelleVille = villeSpinner.getSelectedItem().toString();
            String nouveauSexe = hommeRadio.isChecked() ? "homme" : "femme";

            if (nouveauNom.isEmpty() || nouveauPrenom.isEmpty()) {
                Toast.makeText(ListEtudiantActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            updateEtudiant(etudiant.getId(), nouveauNom, nouveauPrenom, nouvelleVille, nouveauSexe, dialog, progressBarDialog);
        });

        dialog.show();
    }

    private void updateEtudiant(int id, String nom, String prenom, String ville, String sexe,
                                AlertDialog dialog, ProgressBar progressBarDialog) {
        progressBarDialog.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.POST, updateUrl,
                response -> {
                    progressBarDialog.setVisibility(View.GONE);
                    dialog.dismiss();
                    Toast.makeText(this, "Étudiant modifié avec succès!", Toast.LENGTH_SHORT).show();
                    loadEtudiants(); // Rafraîchir la liste
                },
                error -> {
                    progressBarDialog.setVisibility(View.GONE);
                    Log.e("VOLLEY", "Erreur: " + error.getMessage());
                    Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                params.put("nom", nom);
                params.put("prenom", prenom);
                params.put("ville", ville);
                params.put("sexe", sexe);
                return params;
            }
        };

        requestQueue.add(request);
    }
}