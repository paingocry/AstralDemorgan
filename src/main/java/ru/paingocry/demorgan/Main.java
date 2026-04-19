package ru.paingocry.demorgan;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.SQLException;

public class Main extends JavaPlugin {

    private static Main instance;
    private HikariDataSource dataSource;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!connectToDatabase()) {
            getLogger().severe("Не удалось подключиться к базе данных!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getCommand("ajail").setExecutor(new JailCommand());
        getCommand("aunjail").setExecutor(new UnJailCommand());

        Bukkit.getPluginManager().registerEvents(new JailGUIListener(), this);
        Bukkit.getPluginManager().registerEvents(new JailManager(), this);

        getLogger().info("AstralDemorgan успешно загружен!");
    }

    @Override
    public void onDisable() {
        if (dataSource != null) {
            dataSource.close();
            getLogger().info("HikariCP datasource закрыт.");
        }
    }

    private boolean connectToDatabase() {
        try {
            String host = getConfig().getString("database.host");
            int port = getConfig().getInt("database.port");
            String db = getConfig().getString("database.name");
            String user = getConfig().getString("database.user");
            String pass = getConfig().getString("database.password");

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + db + "?useSSL=false&autoReconnect=true");
            config.setUsername(user);
            config.setPassword(pass);
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(5000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

            dataSource = new HikariDataSource(config);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Main getInstance() {
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}