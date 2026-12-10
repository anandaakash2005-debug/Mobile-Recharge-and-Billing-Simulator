package com.recharge.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.recharge.exception.PlanNotFoundException;
import com.recharge.model.ComboPlan;
import com.recharge.model.DataPlan;
import com.recharge.model.Plan;
import com.recharge.model.TalktimePlan;

/** Reads plans from MySQL using plain JDBC. */
@Repository
public class PlanRepository {

    private final DataSource dataSource;

    public PlanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<String> findOperators() {
        List<String> operators = new ArrayList<>();
        String sql = "SELECT DISTINCT operator FROM plans ORDER BY operator";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                operators.add(rs.getString("operator"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return operators;
    }

    public List<Plan> findByOperator(String operator) {
        List<Plan> plans = new ArrayList<>();
        String sql = "SELECT * FROM plans WHERE operator = ? ORDER BY price";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, operator);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    plans.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return plans;
    }

    public Plan findById(int id) {
        String sql = "SELECT * FROM plans WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        throw new PlanNotFoundException(id);
    }

    // POLYMORPHISM: one return type (Plan), but the real object is Talktime/Data/Combo
    private Plan mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String operator = rs.getString("operator");
        double price = rs.getDouble("price");
        int days = rs.getInt("validity_days");
        String type = rs.getString("plan_type");

        return switch (type) {
            case "TALKTIME" -> new TalktimePlan(id, operator, price, days, rs.getDouble("talktime"));
            case "DATA" -> new DataPlan(id, operator, price, days, rs.getDouble("data_gb"));
            default -> new ComboPlan(id, operator, price, days, rs.getDouble("data_gb"));
        };
    }
}
