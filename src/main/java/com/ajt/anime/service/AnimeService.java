package com.ajt.anime.service;

import com.ajt.anime.model.AnimeEntity;
import com.ajt.anime.model.AuthorEntity;
import com.ajt.anime.model.ReviewEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AnimeService {

    private final SessionFactory sessionFactory;

    // Spring sees this constructor and automatically injects the SessionFactory @Bean
    public AnimeService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<AnimeEntity> getAllAnime() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT DISTINCT a FROM AnimeEntity a LEFT JOIN FETCH a.reviews ORDER BY a.animeId",
                    AnimeEntity.class
            ).list();
        }
    }

    public List<AuthorEntity> getAllAuthors() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM AuthorEntity ORDER BY authorId", AuthorEntity.class).list();
        }
    }

    public void addAnime(String name, int runtime, LocalDate airedDate, int authorId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Anime name cannot be empty.");
        }
        if (runtime <= 0 || runtime > 300) {
            throw new IllegalArgumentException("Runtime must be between 1 and 300 minutes.");
        }

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            AuthorEntity author = session.get(AuthorEntity.class, authorId);
            if (author == null) {
                throw new IllegalArgumentException("Selected author does not exist.");
            }

            AnimeEntity anime = new AnimeEntity();
            anime.setAnimeName(name.trim());
            anime.setRuntimeMinutes(runtime);
            anime.setAiredDate(airedDate);
            anime.setAuthor(author);

            session.persist(anime);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public void addReview(int animeId, String reviewerName, int rating, String reviewText) {
        if (reviewerName == null || reviewerName.isBlank()) {
            throw new IllegalArgumentException("Reviewer name is required.");
        }
        if (rating < 1 || rating > 10) {
            throw new IllegalArgumentException("Rating must be between 1 and 10.");
        }
        if (reviewText == null || reviewText.isBlank() || reviewText.length() > 255) {
            throw new IllegalArgumentException("Review sentence must be 1 to 255 characters.");
        }

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            AnimeEntity anime = session.get(AnimeEntity.class, animeId);
            if (anime == null) {
                throw new IllegalArgumentException("Anime not found.");
            }

            ReviewEntity review = new ReviewEntity();
            review.setAnime(anime);
            review.setReviewerName(reviewerName.trim());
            review.setRating(rating);
            review.setReviewText(reviewText.trim());

            session.persist(review);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public void updateRuntime(int animeId, int newRuntime) {
        if (newRuntime <= 0 || newRuntime > 300) {
            throw new IllegalArgumentException("New runtime must be between 1 and 300 minutes.");
        }

        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            AnimeEntity anime = session.get(AnimeEntity.class, animeId);
            if (anime == null) {
                throw new IllegalArgumentException("Anime ID not found.");
            }

            anime.setRuntimeMinutes(newRuntime);
            session.merge(anime);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public void deleteAnime(int animeId) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            AnimeEntity anime = session.get(AnimeEntity.class, animeId);
            if (anime == null) {
                throw new IllegalArgumentException("Anime ID not found.");
            }

            session.remove(anime);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}