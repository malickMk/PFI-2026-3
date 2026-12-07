package com.example.pfi_2026_3;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.pfi_2026_3.databinding.FragmentClassementBinding;

public class ClassementFragment extends Fragment {

    // Clés des arguments du fragment
    public static final String ARG_NUMERO = "numero";
    public static final String ARG_NOMS = "noms";
    public static final String ARG_NOM_CHOIX = "nom_choix";
    public static final String ARG_GAGNEE = "gagnee";

    /**
     * Callback vers l'activité qui affiche le fragment.
     */
    public interface ClassementListener {
        void onTerminer();
    }

    private ClassementListener listener;
    private FragmentClassementBinding binding;

    /**
     * Appelée quand le fragment est attaché à son activité.
     * Le fragment ne reçoit pas son listener par son constructeur :
     * il prend l'activité comme listener, si elle implémente ClassementListener.
     */
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ClassementListener) {
            listener = (ClassementListener) context;
        } 
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClassementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
