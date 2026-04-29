package servlets;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Message;
import model.User;
import service.DBManager;
import service.MessageValidator;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@WebServlet("/message")
public class MessageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        EntityManager em = DBManager.getInstance().getEntityManager();
        try {
            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (user == null || !user.getPassword().equals(password)) {
                resp.setStatus(403);
                return;
            }

            List<Message> messages = em.createQuery(
                            "SELECT m FROM Message m WHERE m.username = :username", Message.class)
                    .setParameter("username", username)
                    .getResultList();

            ObjectMapper om = new ObjectMapper();
            resp.setContentType("application/json;charset=UTF-8");

            om.writeValue(resp.getWriter(), messages);

        } finally {
            em.close();
        }



    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = req.getParameter("username");
        String messageText = req.getParameter("message");

        if (username == null || messageText == null || !MessageValidator.getInstance().isValid(messageText)) {
            resp.setStatus(403);
            resp.getWriter().write("Invalid message or missing parameters.");
            return;
        }

        EntityManager em = DBManager.getInstance().getEntityManager();

        try {
            em.getTransaction().begin();

            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                if (em.getTransaction().isActive()) em.getTransaction().rollback();
                resp.setStatus(403);
                resp.getWriter().write("User not found.");
                return;
            }

            Message msg = new Message();
            msg.setUsername(username);
            msg.setMessage(messageText);

            em.persist(msg);
            em.getTransaction().commit();


            resp.setStatus(200);
            resp.getWriter().write("Message sent successfully");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            resp.setStatus(501);
            resp.getWriter().write("Database error occurred.");
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
