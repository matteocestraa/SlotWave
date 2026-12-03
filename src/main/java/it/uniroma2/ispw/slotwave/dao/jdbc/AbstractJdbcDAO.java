package it.uniroma2.ispw.slotwave.dao.jdbc;

import it.uniroma2.ispw.slotwave.exception.DAOException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractJdbcDAO<T> {
    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected final JdbcConnectionProvider provider;

    protected AbstractJdbcDAO(JdbcConnectionProvider provider) {
        this.provider = provider;
    }

    protected abstract RowMapper<T> mapper();

    protected List<T> query(String sql, Object... params) {
        try (PreparedStatement ps = provider.getConnection().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapper().map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new DAOException("Query failed: " + sql, e);
        }
    }

    protected Optional<T> queryOne(String sql, Object... params) {
        return query(sql, params).stream().findFirst();
    }

    protected void update(String sql, Object... params) {
        try (PreparedStatement ps = provider.getConnection().prepareStatement(sql)) {
            bind(ps, params);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Update failed: " + sql, e);
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
