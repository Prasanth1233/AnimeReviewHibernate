package com.ajt.anime.web;

import com.ajt.anime.config.HibernateSpringConfig;
import com.ajt.anime.service.AnimeService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/anime")
public class AnimeControllerServlet extends HttpServlet {

    private AnnotationConfigApplicationContext springContext;
    private AnimeService animeService;

    @Override
    public void init() throws ServletException {
        springContext = new AnnotationConfigApplicationContext(HibernateSpringConfig.class);
        animeService = springContext.getBean(AnimeService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        req.setAttribute("authors", animeService.getAllAuthors());
        req.setAttribute("animeList", animeService.getAllAnime());
        req.getRequestDispatcher("/anime-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("addAnime".equals(action)) {
                String name = req.getParameter("animeName");
                int runtime = Integer.parseInt(req.getParameter("runtimeMinutes"));
                LocalDate airedDate = LocalDate.parse(req.getParameter("airedDate"));
                int authorId = Integer.parseInt(req.getParameter("authorId"));
                animeService.addAnime(name, runtime, airedDate, authorId);
                session.setAttribute("flashMsg", "Anime added successfully.");
            } else if ("addReview".equals(action)) {
                int animeId = Integer.parseInt(req.getParameter("animeId"));
                String reviewer = req.getParameter("reviewerName");
                int rating = Integer.parseInt(req.getParameter("rating"));
                String text = req.getParameter("reviewText");
                animeService.addReview(animeId, reviewer, rating, text);
                session.setAttribute("flashMsg", "Review submitted successfully.");
            } else if ("updateRuntime".equals(action)) {
                int animeId = Integer.parseInt(req.getParameter("animeId"));
                int newRuntime = Integer.parseInt(req.getParameter("newRuntime"));
                animeService.updateRuntime(animeId, newRuntime);
                session.setAttribute("flashMsg", "Anime runtime updated.");
            } else if ("deleteAnime".equals(action)) {
                int animeId = Integer.parseInt(req.getParameter("animeId"));
                animeService.deleteAnime(animeId);
                session.setAttribute("flashMsg", "Anime deleted.");
            }
            resp.sendRedirect(req.getContextPath() + "/anime");
        } catch (NumberFormatException | DateTimeParseException e) {
            req.setAttribute("errorMsg", "Invalid number or date format.");
            req.setAttribute("authors", animeService.getAllAuthors());
            req.setAttribute("animeList", animeService.getAllAnime());
            req.getRequestDispatcher("/anime-list.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("errorMsg", e.getMessage());
            req.setAttribute("authors", animeService.getAllAuthors());
            req.setAttribute("animeList", animeService.getAllAnime());
            req.getRequestDispatcher("/anime-list.jsp").forward(req, resp);
        }
    }

    @Override
    public void destroy() {
        if (springContext != null) {
            springContext.close();
        }
    }
}