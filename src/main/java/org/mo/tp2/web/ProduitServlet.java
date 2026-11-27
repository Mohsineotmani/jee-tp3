
package  org.mo.tp2.web ;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.mo.tp2.model.Produit;
import org.mo.tp2.model.ProduitDAO;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDAO dao;

    @Override
    public void init() {
        dao = (ProduitDAO) getServletContext()
                .getAttribute("produitDAO");
    }

    // GET
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        // Liste des produits
        if (action == null) {

            req.setAttribute("produits", dao.findAll());

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/list.jsp"
            ).forward(req, resp);

        }

        // Nouveau produit
        else if (action.equals("new")) {

            req.setAttribute("produit", new Produit());

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

        }

        // Modifier un produit
        else if (action.equals("edit")) {

            try {
                Long id = Long.parseLong(req.getParameter("id"));

                Produit p = dao.findById(id);

                if (p == null) {
                    resp.sendError(404);
                    return;
                }

                req.setAttribute("produit", p);

                req.getRequestDispatcher(
                        "/WEB-INF/views/produits/form.jsp"
                ).forward(req, resp);

            } catch (Exception e) {
                resp.sendError(404);
            }

        } else {
            resp.sendError(404);
        }
    }

    // POST
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        // Supprimer
        if ("delete".equals(action)) {

            Long id = Long.parseLong(req.getParameter("id"));

            dao.delete(id);

            req.getSession().setAttribute(
                    "flash", "Produit supprimé avec succès."
            );

            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        // Récupérer les valeurs
        String idText = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixText = req.getParameter("prix");
        String stockText = req.getParameter("stock");

        Map<String, String> erreurs = new HashMap<>();

        // Validation du nom
        if (nom == null || nom.trim().length() < 2
                || nom.trim().length() > 50) {
            erreurs.put("nom", "Nom obligatoire (2 à 50 caractères).");
        }

        // Validation du prix
        BigDecimal prix = null;

        try {
            prix = new BigDecimal(prixText);

            if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                erreurs.put("prix", "Le prix doit être positif.");
            }

        } catch (Exception e) {
            erreurs.put("prix", "Prix invalide.");
        }

        // Validation du stock
        int stock = 0;

        try {
            if (stockText != null && !stockText.trim().isEmpty()) {
                stock = Integer.parseInt(stockText);

                if (stock < 0) {
                    erreurs.put("stock", "Stock doit être positif ou nul.");
                }
            }
        } catch (Exception e) {
            erreurs.put("stock", "Stock invalide.");
        }

        // Validation description
        if (description != null && description.length() > 255) {
            erreurs.put("description", "Maximum 255 caractères.");
        }

        // Préparer le produit
        Produit p = new Produit();

        if (idText != null && !idText.isEmpty()) {
            try {
                p.setId(Long.parseLong(idText));
            } catch (NumberFormatException e) {
                erreurs.put("nom", "Identifiant invalide.");
            }
        }

        p.setNom(nom);
        p.setDescription(description);
        p.setPrix(prix);
        p.setStock(stock);

        // S'il existe des erreurs
        if (!erreurs.isEmpty()) {

            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", p);

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

        // Enregistrer le produit
        dao.save(p);

        req.getSession().setAttribute(
                "flash", "Produit enregistré avec succès."
        );

        resp.sendRedirect(req.getContextPath() + "/produits");


        /*
        // avec ca si utilisateur fait un reload  its send another post(add product) , even we are in the list page
        req.setAttribute("products"  , dao.findAll());
        req.getRequestDispatcher(
                "/WEB-INF/views/produits/list.jsp"
        ).forward(req, resp);*/
    }
}
