package org.mo.tp2.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.mo.tp2.dao.ProduitDao;
import org.mo.tp2.dao.ProduitDaoJdbc;


@WebListener
public class AppInitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ProduitDao produitDao = new ProduitDaoJdbc();

        sce.getServletContext().setAttribute("produitDAO", produitDao);


    }
}
