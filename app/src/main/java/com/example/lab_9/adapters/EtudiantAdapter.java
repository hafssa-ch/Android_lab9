package com.example.lab_9.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab_9.R;
import com.example.lab_9.beans.Etudiant;
import java.util.List;

public class EtudiantAdapter extends RecyclerView.Adapter<EtudiantAdapter.ViewHolder> {

    private final List<Etudiant> etudiantList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Etudiant etudiant);
        void onDeleteClick(Etudiant etudiant);
    }

    public EtudiantAdapter(List<Etudiant> etudiantList, OnItemClickListener listener) {
        this.etudiantList = etudiantList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_etudiant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Etudiant etudiant = etudiantList.get(position);

        String nomComplet = etudiant.getPrenom() + " " + etudiant.getNom();
        holder.tvNomPrenom.setText(nomComplet);

        String villeText = "Ville: " + etudiant.getVille();
        holder.tvVille.setText(villeText);

        String genreText = "Genre: " + etudiant.getSexe();
        holder.tvGenre.setText(genreText);

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(etudiant));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(etudiant));
    }

    @Override
    public int getItemCount() {
        return etudiantList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvNomPrenom;
        public final TextView tvVille;
        public final TextView tvGenre;
        public final Button btnEdit;
        public final Button btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNomPrenom = itemView.findViewById(R.id.tvNomPrenom);
            tvVille = itemView.findViewById(R.id.tvVille);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}