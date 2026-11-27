package org.mo.tp2.web;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mo.tp2.dao.FabriqueConnexion;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

       /* HttpSession session = req.getSession();
        String user = (String) session.getAttribute("user");

        if (user == null) {
            resp.sendRedirect("/tp2/login");
            return;
        }

        req.setAttribute("user" , user);

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req,resp);*/

        String sql = "SELECT id, nom, prix FROM produit ORDER BY nom";
        try (Connection conn = FabriqueConnexion.getConnexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%d %-12s %8.2f%n", rs.getInt("id"),
                        rs.getString("nom"), rs.getBigDecimal("prix"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // TODO 1 : récupérer "user" dans la session (sans créer de session)

        HttpSession session = req.getSession();
        String user = (String) session.getAttribute("user");
        /*if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }*/

        // TODO 2 : le placer dans la requête : req.setAttribute("user", ...)
        req.setAttribute("user", user);
        // TODO 3 : forward vers /WEB-INF/views/dashboard.jsp
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);


    }
}
