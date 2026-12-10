package com.recharge.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.recharge.model.RechargeRecord;

/** Saves and reads recharge transactions using plain JDBC. */
@Repository
public class RechargeRepository {

    private static final String SELECT_BASE =
            "SELECT r.txn_id, r.customer_name, r.mobile, p.operator, p.plan_type, "
          + "r.amount, r.gst, r.discount, r.total, r.created_at "
          + "FROM recharges r JOIN plans p ON r.plan_id = p.id ";

    private final DataSource dataSource;

    public RechargeRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(RechargeRecord r, int planId) {
        String sql = "INSERT INTO recharges (txn_id, customer_name, mobile, plan_id, amount, gst, discount, total) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getTxnId());
            ps.setString(2, r.getCustomerName());
            ps.setString(3, r.getMobile());
            ps.setInt(4, planId);
            ps.setDouble(5, r.getAmount());
            ps.setDouble(6, r.getGst());
            ps.setDouble(7, r.getDiscount());
            ps.setDouble(8, r.getTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    public List<RechargeRecord> findAll() {
        return query(SELECT_BASE + "ORDER BY r.id DESC", null);
    }

    public List<RechargeRecord> findByMobile(String mobile) {
        return query(SELECT_BASE + "WHERE r.mobile = ? ORDER BY r.id DESC", mobile);
    }

    private List<RechargeRecord> query(String sql, String mobile) {
        List<RechargeRecord> list = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (mobile != null) {
                ps.setString(1, mobile);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RechargeRecord(
                            rs.getString("txn_id"), rs.getString("customer_name"), rs.getString("mobile"),
                            rs.getString("operator"), rs.getString("plan_type"),
                            rs.getDouble("amount"), rs.getDouble("gst"), rs.getDouble("discount"),
                            rs.getDouble("total"), rs.getString("created_at").substring(0, 19)));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return list;
    }
}
