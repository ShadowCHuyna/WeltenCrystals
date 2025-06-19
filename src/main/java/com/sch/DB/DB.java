package com.sch.DB;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.sch.WeltenCrystals;
import com.sch.Crystals.Crystal;
import com.sch.Crystals.CrystalManager;

public class DB {
    private Connection connection;
    private CrystalManager crystalManager = CrystalManager.PickMe();

    private static DB self;

    private DB() {
        File dbFile = new File(WeltenCrystals.PickMe().getDataFolder(), "crystals.db");
        if (!dbFile.exists()) {
            try {
                dbFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:"+dbFile.getAbsolutePath());
            createTables();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static DB PickMe() {
        if (DB.self == null) DB.self = new DB();
        return DB.self;
    }

    private void createTables() {
        String createPlayersTable = """
                    CREATE TABLE IF NOT EXISTS players (
                        uuid TEXT PRIMARY KEY
                    );
                """;

        String createCrystalsTable = """
                    CREATE TABLE IF NOT EXISTS crystals (
                        id TEXT PRIMARY KEY
                    );
                """;

        String createPlayerCrystalsTable = """
                    CREATE TABLE IF NOT EXISTS player_crystals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        player_uuid TEXT,
                        crystal_id TEXT,
                        crystal_position INTEGER NOT NULL,
                        count INTEGER NOT NULL,

                        FOREIGN KEY(player_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
                        FOREIGN KEY(crystal_id) REFERENCES crystals(id) ON DELETE CASCADE
                    );
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createPlayersTable);
            stmt.execute(createCrystalsTable);
            stmt.execute(createPlayerCrystalsTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void initCrystals(Crystal[] crystals) {
        String insertCrystalSQL = "INSERT OR IGNORE INTO crystals (id) VALUES (?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insertCrystalSQL)) {
            for (Crystal crystal : crystals) {
                pstmt.setString(1, crystal.getId());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addCrystalToPlayer(UUID player, Crystal crystal, int position, int count) {
        String insertPlayer = "INSERT OR IGNORE INTO players (uuid) VALUES (?)";
        String insertPlayerCrystal = "INSERT OR IGNORE INTO player_crystals (player_uuid, crystal_id, crystal_position, count) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmtPlayer = connection.prepareStatement(insertPlayer);
                PreparedStatement pstmtCrystal = connection.prepareStatement(insertPlayerCrystal);) {

            String uuidStr = player.toString();

            // Вставить игрока (если не существует)
            pstmtPlayer.clearParameters();
            pstmtPlayer.setString(1, uuidStr);
            pstmtPlayer.executeUpdate();

            // System.out.println(crystal);
            // System.out.println(position);
            // System.out.println("=================================");
            // Привязать кристалл к игроку
            pstmtCrystal.clearParameters();
            pstmtCrystal.setString(1, uuidStr);
            pstmtCrystal.setString(2, crystal.getId());
            pstmtCrystal.setInt(3, position);
            pstmtCrystal.setInt(4, count);
            pstmtCrystal.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeCrystalFromPlayer(UUID player, Crystal crystal, int position) {
        String deleteCrystal = "DELETE FROM player_crystals WHERE player_uuid = ? AND crystal_id = ? AND crystal_position = ?";

        try (PreparedStatement pstmtDelete = connection.prepareStatement(deleteCrystal);) {

            String uuidStr = player.toString();

            // Удалить кристалл
            pstmtDelete.clearParameters();
            pstmtDelete.setString(1, uuidStr);
            pstmtDelete.setString(2, crystal.getId());
            pstmtDelete.setInt(3, position);
            pstmtDelete.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void disconect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public GetCrystalsC[] getCrystalsByPlayer(UUID player) {
        String query = """
                    SELECT crystal_id, crystal_position, count FROM player_crystals WHERE player_uuid = ?
                """;

        List<GetCrystalsC> crystals = new ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, player.toString());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                // System.out.println("next");
                String crystalId = rs.getString("crystal_id");
                int position = rs.getInt("crystal_position");
                int count = rs.getInt("count");

                Crystal crystal = crystalManager.GetCrystalByID(crystalId); 
                if (crystal != null) {
                    crystals.add(new GetCrystalsC(crystal, position, count));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return crystals.toArray(new GetCrystalsC[0]);
    }


    
}
