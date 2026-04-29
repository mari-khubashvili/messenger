package servlets;


import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import service.DBManager;

import java.io.IOException;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || username.trim().length() < 3 ||
                password == null || password.trim().length() < 8) {
            resp.setStatus(400);
            resp.getWriter().write("Invalid username (min 3) or password (min 8)");
            return;
        }

        EntityManager em = DBManager.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Long count = em.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                    .setParameter("username", username)
                    .getSingleResult();

            if (count > 0) {
                tx.rollback();
                resp.setStatus(409);
                resp.getWriter().write("Username is already taken");
                return;
            }

            User user = new User();
            user.setUsername(username);
            user.setPassword(password);

            em.persist(user);
            tx.commit();

            resp.setStatus(201);
            resp.getWriter().write("User created successfully");

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            resp.setStatus(500);
            resp.getWriter().write("Internal Server Error");
            e.printStackTrace();

        } finally {
            em.close();
        }
        System.out.println("USERNAME: " + username);
    }
}

