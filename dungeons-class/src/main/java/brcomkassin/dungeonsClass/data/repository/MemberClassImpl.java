package brcomkassin.dungeonsClass.data.repository;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.dungeonsClass.data.DatabaseSource;
import brcomkassin.dungeonsClass.data.model.MemberClass;
import com.google.gson.Gson;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MemberClassImpl extends MemberClassRepository {

    private final Gson gson = new Gson();

    public MemberClassImpl(HikariDataSource source) {
        super(source);
        init();
    }

    @Override
    public void init() {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement(
                     "CREATE TABLE IF NOT EXISTS member_class (" +
                             "id VARCHAR(36) PRIMARY KEY," +
                             "classe VARCHAR(64) NOT NULL," +
                             "data TEXT NOT NULL)"
             )) {
            statement.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void merge(MemberClass memberClass) {
        String json = gson.toJson(memberClass);

        try (var connection = source.getConnection();
             var statement = connection.prepareStatement(
                     "INSERT INTO member_class (`id`, `classe`, `data`) " +
                             "VALUES (?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE `classe` = VALUES(`classe`), `data` = VALUES(`data`);"
             )) {
            statement.setString(1, memberClass.getId().toString());
            statement.setString(2, memberClass.getClasse());
            statement.setString(3, json);
            statement.executeUpdate();
        } catch (SQLException e) {
            KColoredLogger.error("Erro ao salvar membro na class: " + memberClass.getDungeonClass().getName());
        }
    }

    @Override
    public List<MemberClass> findByClasse(String classe) {
        List<MemberClass> members = new ArrayList<>();
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT data FROM member_class WHERE classe = ?"
             )) {
            statement.setString(1, classe);
            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    String json = result.getString("data");
                    MemberClass member = gson.fromJson(json, MemberClass.class);
                    if (member != null) {
                        members.add(member);
                    }
                }
            }
        } catch (SQLException e) {
            KColoredLogger.error("Erro ao buscar membros da classe: " + classe);
        }
        return members;
    }


    @Override
    public Optional<MemberClass> find(String id) {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT data FROM member_class WHERE id = ?"
             )) {
            statement.setString(1, id);
            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    String json = result.getString("data");
                    MemberClass memberClass = gson.fromJson(json, MemberClass.class);

                    if (memberClass == null) {
                        KColoredLogger.error("Erro ao buscar member class: " + id);
                        return Optional.empty();
                    }
                    return Optional.of(memberClass);
                }
            }
        } catch (SQLException e) {
            KColoredLogger.error("Erro ao buscar member class: " + id);
        }
        return Optional.empty();
    }

    @Override
    public void remove(MemberClass member) {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement(
                     "DELETE FROM member_class WHERE id = ?"
             )) {
            statement.setString(1, member.getId().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            KColoredLogger.error("Erro ao remover membro da class: " + member.getDungeonClass().getName());
        }
    }
}
