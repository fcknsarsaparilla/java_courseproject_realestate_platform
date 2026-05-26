package com.realestate.listener;

import com.realestate.util.HibernateUtil;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Слушатель жизненного цикла приложения.
 * Инициализирует Hibernate при старте и закрывает при остановке.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger logger = LogManager.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        logger.info("=== Старт приложения: Real Estate Platform ===");
        try {
            HibernateUtil.init();
            logger.info("Hibernate инициализирован успешно");
        } catch (Exception e) {
            logger.fatal("Критическая ошибка инициализации Hibernate", e);
            throw new RuntimeException("Не удалось инициализировать базу данных", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("=== Остановка приложения: Real Estate Platform ===");
        HibernateUtil.shutdown();
        logger.info("Ресурсы освобождены");
    }
}
