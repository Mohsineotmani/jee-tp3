package org.mo.tp2.web;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.mo.tp2.VenteDaoJdbc;
import org.mo.tp2.dao.VenteDao;
import org.mo.tp2.exception.DonneesException;
import org.mo.tp2.exception.StockInsuffisantException;


import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() {
        venteDao = new VenteDaoJdbc();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        try {
            long id = Long.parseLong(
                    request.getParameter("produitId"));

            int quantite = Integer.parseInt(
                    request.getParameter("quantite"));

            if (quantite <= 0) {
                throw new IllegalArgumentException();
            }

            venteDao.vendre(id, quantite);

            request.getSession().setAttribute(
                    "flash", "Vente effectuée avec succès");

        } catch (StockInsuffisantException e) {

            request.getSession().setAttribute(
                    "flash", "Stock insuffisant");

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "flash", "Données invalides");

        } catch (DonneesException e) {

            throw new ServletException(e);
        }

        response.sendRedirect(
                request.getContextPath() + "/produits");
    }
}
