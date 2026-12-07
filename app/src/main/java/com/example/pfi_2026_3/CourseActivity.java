package com.example.pfi_2026_3;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pfi_2026_3.databinding.ActivityCourseBinding;

import java.util.ArrayList;
import java.util.List;

public class CourseActivity extends AppCompatActivity implements CourseMoteur.CourseListener {

    private static final long DELAI_APRES_COURSE_MS = 1200;

    private ActivityCourseBinding binding;
    private final List<Animator> animations = new ArrayList<>();

    // Les vues des 4 pistes, dans l'ordre du layout (piste 1 à 4).
    // Chaque escargot a toujours la même piste : la piste 1 (indice 0) est celle du 1er escargot
    // de EscargotsDonnees (Flash), la piste 2 (indice 1) celle du 2e (Turbo), etc.
    // indexPiste(escargot) donne l'indice d'un escargot dans ces tableaux.
    private TextView[] tvNoms;
    private FrameLayout[] flPistes;
    private ImageView[] ivEscargots;

    private Competition competition;
    private CourseMoteur moteur;
    private boolean detruite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        competition = Competition.getInstance();
        if (competition.getChoix() == null) {
            finish();
            return;
        }

        lierPistes();
        preparerCourse();
    }

    private void lierPistes() {
        tvNoms = new TextView[]{binding.tvNomPiste1, binding.tvNomPiste2,
                binding.tvNomPiste3, binding.tvNomPiste4};
        flPistes = new FrameLayout[]{binding.flPiste1, binding.flPiste2,
                binding.flPiste3, binding.flPiste4};
        ivEscargots = new ImageView[]{binding.ivEscargot1, binding.ivEscargot2,
                binding.ivEscargot3, binding.ivEscargot4};
    }

    private int indexPiste(Escargot escargot) {
        return EscargotsDonnees.getEscargots().indexOf(escargot);
    }

    private void preparerCourse() {
        binding.tvTitreCourse.setText(getString(R.string.titre_course,
                competition.getNumeroCourse(), competition.getNombreCourses()));

        for (Escargot escargot : competition.getEnCourse()) {
            int i = indexPiste(escargot);
            if (escargot.equals(competition.getChoix())) {
                tvNoms[i].setText(getString(R.string.nom_piste_choix, escargot.getNom()));
            } else {
                tvNoms[i].setText(escargot.getNom());
            }
            ivEscargots[i].setColorFilter(escargot.getCouleur());
        }

        binding.llPistes.post(this::animerDepart);
    }

    private void animerDepart() {
        if (detruite) {
            return;
        }
        List<Animator> entrees = new ArrayList<>();
        int index = 0;
        for (Escargot escargot : competition.getEnCourse()) {
            ImageView ivEscargot = ivEscargots[indexPiste(escargot)];
            ObjectAnimator entree = ObjectAnimator.ofFloat(ivEscargot, "translationX", -300f, 0f);
            entree.setDuration(500);
            entree.setStartDelay(index * 120L);
            entrees.add(entree);
            index++;
        }

        AnimatorSet depart = new AnimatorSet();
        depart.playTogether(entrees);
        depart.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                animations.remove(animation);
                if (!detruite) {
                    demarrerCourse();
                }
            }
        });
        animations.add(depart);
        depart.start();
    }

    private void demarrerCourse() {
        moteur = new CourseMoteur(competition.getEnCourse(), this);
        moteur.demarrer();
    }

    @Override
    public void onProgression(Escargot escargot, int position, long dureeMs) {
        if (detruite) {
            return;
        }
        int i = indexPiste(escargot);
        float largeurUtile = flPistes[i].getWidth() - ivEscargots[i].getWidth();
        float cible = largeurUtile * position / CourseMoteur.DISTANCE;

        ObjectAnimator deplacement = ObjectAnimator.ofFloat(ivEscargots[i], "translationX", cible);
        deplacement.setDuration(dureeMs);
        deplacement.setInterpolator(new LinearInterpolator());
        deplacement.setAutoCancel(true);
        deplacement.start();
    }

    @Override
    public void onCourseTerminee(List<Escargot> classement) {
        if (detruite) {
            return;
        }
        competition.enregistrer(classement);
    }

    private void afficherClassement() {
        ResultatCourse resultat = competition.getDernierResultat();
        ArrayList<String> noms = new ArrayList<>();
        for (Escargot escargot : resultat.getClassement()) {
            noms.add(escargot.getNom());
        }
    }

    @Override
    protected void onDestroy() {
        detruite = true;
        if (moteur != null) {
            moteur.arreter();
        }
        for (Animator animation : new ArrayList<>(animations)) {
            animation.cancel();
        }
        super.onDestroy();
    }
}
