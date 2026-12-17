package app.DAO;

import app.entities.Exercise;
import app.entities.ExerciseBodyPart;
import app.entities.ExerciseEquipment;
import app.entities.ExerciseTargetMuscle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExerciseDAO {

    private final EntityManagerFactory emf;

    public ExerciseDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void saveExerciseList(List<Exercise> list) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            for (Exercise e : list) {
                em.persist(e);
            }
            em.getTransaction().commit();
        }
    }

    public List<Exercise> getAllExercises(int page) {
        int pageSize = 20;
        try (EntityManager em = emf.createEntityManager()) {
            List<Exercise> exercises = em.createQuery("SELECT e FROM Exercise e ORDER BY e.id", Exercise.class)
                    .setFirstResult((page - 1) * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();
            for (Exercise e : exercises) {
                int bpSize = e.getBodyParts().size();
                int tmSize = e.getTargetMuscles().size();
                int smSize = e.getSecondaryMuscles().size();
                int eSize = e.getEquipments().size();
            }
            return exercises;
        }
    }

    public Exercise getById(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            Exercise found = em.find(Exercise.class, id);
            if (found != null) {
                int bpSize = found.getBodyParts().size();
                int tmSize = found.getTargetMuscles().size();
                int smSize = found.getSecondaryMuscles().size();
                int eSize = found.getEquipments().size();

            }
            return found;
        }
    }

    public Exercise saveExercise(Exercise exercise) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            exercise.setBodyParts(checkBodyParts(em, exercise));
            exercise.setEquipments(checkEquipments(em, exercise));
            exercise.setTargetMuscles(checkTargetMuscles(em, exercise));

            em.persist(exercise);
            em.getTransaction().commit();
            return exercise;
        }
    }

    public Exercise updateExercise(Exercise exercise) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            exercise.setBodyParts(checkBodyParts(em, exercise));
            exercise.setEquipments(checkEquipments(em, exercise));
            exercise.setTargetMuscles(checkTargetMuscles(em, exercise));

            Exercise updated = em.merge(exercise);
            em.getTransaction().commit();
            return updated;
        }
    }

    public boolean deleteExercise(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Exercise exercise = em.find(Exercise.class, id);
            if (exercise == null) {
                em.getTransaction().rollback();
                return false;
            }

            em.remove(exercise);
            em.getTransaction().commit();
            return true;
        }
    }

    public long getExerciseAmount() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT COUNT(e) FROM Exercise e", Long.class).getSingleResult();
        }
    }

    public long getEquipmentAmount() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT COUNT(e) FROM ExerciseEquipment e", Long.class).getSingleResult();
        }
    }

    public long getBodyPartAmount() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT COUNT(b) FROM ExerciseBodyPart b", Long.class).getSingleResult();
        }
    }

    public long getTargetMuscleAmount() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT COUNT(t) FROM ExerciseTargetMuscle t", Long.class).getSingleResult();
        }
    }

    private Set<ExerciseBodyPart> checkBodyParts(EntityManager em, Exercise exercise) {
        Set<ExerciseBodyPart> bodyParts = new HashSet<>();

        for (ExerciseBodyPart bp : exercise.getBodyParts()) {
            ExerciseBodyPart found = em.createQuery(
                            "SELECT b FROM ExerciseBodyPart b WHERE b.bodyPart = :name",
                            ExerciseBodyPart.class)
                    .setParameter("name", bp.getBodyPart())
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (found == null) {
                found = new ExerciseBodyPart();
                found.setBodyPart(bp.getBodyPart());
                em.persist(found);
            }
            bodyParts.add(found);
        }
        return bodyParts;
    }

    private Set<ExerciseEquipment> checkEquipments(EntityManager em, Exercise exercise) {
        Set<ExerciseEquipment> equipments = new HashSet<>();

        for (ExerciseEquipment eq : exercise.getEquipments()) {
            ExerciseEquipment found = em.createQuery(
                            "SELECT e FROM ExerciseEquipment e WHERE e.equipment = :name",
                            ExerciseEquipment.class)
                    .setParameter("name", eq.getEquipment())
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (found == null) {
                found = new ExerciseEquipment();
                found.setEquipment(eq.getEquipment());
                em.persist(found);
            }
            equipments.add(found);
        }
        return equipments;
    }


    private Set<ExerciseTargetMuscle> checkTargetMuscles(EntityManager em, Exercise exercise) {
        Set<ExerciseTargetMuscle> targetMuscles = new HashSet<>();

        for (ExerciseTargetMuscle tm : exercise.getTargetMuscles()) {
            ExerciseTargetMuscle found = em.createQuery(
                            "SELECT t FROM ExerciseTargetMuscle t WHERE t.targetMuscle = :name",
                            ExerciseTargetMuscle.class)
                    .setParameter("name", tm.getTargetMuscle())
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (found == null) {
                found = new ExerciseTargetMuscle();
                found.setTargetMuscle(tm.getTargetMuscle());
                em.persist(found);
            }
            targetMuscles.add(found);
        }
        return targetMuscles;
    }
}
