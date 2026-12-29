package com.example.wms.dao;

import com.example.wms.entity.OutboundRecord;
import com.example.wms.exception.DataAccessException;
import com.example.wms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 出库记录数据访问对象。
 */
public class OutboundDao {

    public List<OutboundRecord> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        String sql = "SELECT r.id, r.outbound_no, r.goods_id, g.goods_no, g.name AS goods_name, g.unit, " +
                "r.location, r.quantity, r.target, r.operator, r.outbound_time, r.remark " +
                "FROM outbound_record r JOIN goods g ON g.id = r.goods_id " +
                "WHERE (? = '' OR r.outbound_no LIKE ? OR g.goods_no LIKE ? OR g.name LIKE ? OR r.target LIKE ?) " +
                "ORDER BY r.outbound_time DESC, r.id DESC";

        List<OutboundRecord> list = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kw);
            statement.setString(2, like);
            statement.setString(3, like);
            statement.setString(4, like);
            statement.setString(5, like);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询出库记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    public String findMaxNoByPrefix(Connection connection, String prefix) {
        String sql = "SELECT outbound_no FROM outbound_record WHERE outbound_no LIKE ? ORDER BY outbound_no DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, prefix + "%");
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("生成出库单号失败：" + e.getMessage(), e);
        }
    }

    public void insert(Connection connection, OutboundRecord record) {
        String sql = "INSERT INTO outbound_record " +
                "(outbound_no, goods_id, location, quantity, target, operator, outbound_time, remark) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.getOutboundNo());
            statement.setLong(2, record.getGoodsId());
            statement.setString(3, record.getLocation());
            statement.setInt(4, record.getQuantity());
            statement.setString(5, record.getTarget());
            statement.setString(6, record.getOperator());
            statement.setObject(7, record.getOutboundTime());
            statement.setString(8, record.getRemark());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("写入出库记录失败：" + e.getMessage(), e);
        }
    }

    public boolean existsByGoodsId(long goodsId) {
        String sql = "SELECT COUNT(*) FROM outbound_record WHERE goods_id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, goodsId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("检查货物出库引用失败：" + e.getMessage(), e);
        }
    }

    private OutboundRecord map(ResultSet rs) throws SQLException {
        OutboundRecord record = new OutboundRecord();
        record.setId(rs.getLong("id"));
        record.setOutboundNo(rs.getString("outbound_no"));
        record.setGoodsId(rs.getLong("goods_id"));
        record.setGoodsNo(rs.getString("goods_no"));
        record.setGoodsName(rs.getString("goods_name"));
        record.setUnit(rs.getString("unit"));
        record.setLocation(rs.getString("location"));
        record.setQuantity(rs.getInt("quantity"));
        record.setTarget(rs.getString("target"));
        record.setOperator(rs.getString("operator"));
        record.setOutboundTime(rs.getObject("outbound_time", LocalDateTime.class));
        record.setRemark(rs.getString("remark"));
        return record;
    }
}
